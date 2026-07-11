package com.dormops.project.service.impl;

import com.dormops.project.constant.OperationTypeConstant;
import com.dormops.project.constant.RentFeeMessageConstant;
import com.dormops.project.constant.RentFeeStatusConstant;
import com.dormops.project.entity.Employee;
import com.dormops.project.entity.RentFee;
import com.dormops.project.entity.dto.RentFeeCalculateDTO;
import com.dormops.project.entity.dto.RentFeeConfirmDTO;
import com.dormops.project.entity.dto.RentFeeQueryDTO;
import com.dormops.project.entity.vo.OccupancySegmentVO;
import com.dormops.project.entity.vo.RentFeeCalculateResultVO;
import com.dormops.project.entity.vo.RentFeeConfirmResultVO;
import com.dormops.project.entity.vo.RentFeeVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.EmployeeMapper;
import com.dormops.project.mapper.RentFeeMapper;
import com.dormops.project.service.OperationLogService;
import com.dormops.project.service.RentFeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 寮費管理業務実装クラス。
 * 02_業務ロジック詳細設計書.md 1節の寮費算定・確定・確定解除ロジックを実装する。
 */
@Service
public class RentFeeServiceImpl implements RentFeeService {

    @Autowired
    private RentFeeMapper rentFeeMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 寮費一覧を取得する。
     */
    @Override
    public List<RentFeeVO> getRentFeeList(RentFeeQueryDTO queryDTO) {
        return rentFeeMapper.selectByCondition(queryDTO);
    }

    /**
     * 対象年月の寮費を一括算定する（02-1.2）。
     * 当該年月と重複する入居履歴を社員単位でグルーピングし、各区間の
     * daily_base_rent×重複在籍日数を合計して算出する。既に確定済み（status=1）の
     * 社員・対象年月の組は再算定せずスキップする。未確定で既存のレコードがある場合は
     * 上書き更新し、存在しない場合は新規登録する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RentFeeCalculateResultVO calculateRentFees(RentFeeCalculateDTO calculateDTO) {
        String targetYearMonth = calculateDTO.getTargetYearMonth();
        List<OccupancySegmentVO> segments = rentFeeMapper.selectOverlappingSegmentsForMonth(targetYearMonth);

        Map<Long, List<OccupancySegmentVO>> segmentsByEmployee = segments.stream()
                .collect(Collectors.groupingBy(OccupancySegmentVO::getEmployeeId, LinkedHashMap::new, Collectors.toList()));

        int calculatedCount = 0;
        int skippedCount = 0;

        for (List<OccupancySegmentVO> employeeSegments : segmentsByEmployee.values()) {
            Long employeeId = employeeSegments.get(0).getEmployeeId();
            RentFee existing = rentFeeMapper.selectByEmployeeAndMonth(employeeId, targetYearMonth);

            if (existing != null && RentFeeStatusConstant.CONFIRMED.equals(existing.getStatus())) {
                skippedCount++;
                continue;
            }

            applyCalculation(existing, employeeId, targetYearMonth, employeeSegments);
            calculatedCount++;
        }

        return new RentFeeCalculateResultVO(calculatedCount, skippedCount);
    }

    /**
     * 1人分の区間集計から算出金額・算出根拠を組み立て、登録または更新する。
     * 代表とする入居履歴IDは、複数区間がある場合は入寮日が最も新しいものを採用する。
     */
    private void applyCalculation(RentFee existing, Long employeeId, String targetYearMonth,
                                   List<OccupancySegmentVO> employeeSegments) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        StringBuilder basisBuilder = new StringBuilder();
        OccupancySegmentVO representative = null;

        for (OccupancySegmentVO segment : employeeSegments) {
            BigDecimal segmentAmount = segment.getDailyBaseRent()
                    .multiply(BigDecimal.valueOf(segment.getOccupiedDays()))
                    .setScale(0, RoundingMode.HALF_UP);
            totalAmount = totalAmount.add(segmentAmount);

            if (basisBuilder.length() > 0) {
                basisBuilder.append("、");
            }
            basisBuilder.append(segment.getDormitoryName()).append(' ').append(segment.getRoomName())
                    .append("：日額基準料金").append(segment.getDailyBaseRent().stripTrailingZeros().toPlainString())
                    .append("円×").append(segment.getOccupiedDays()).append('日');

            if (representative == null || segment.getMoveInDate().isAfter(representative.getMoveInDate())) {
                representative = segment;
            }
        }

        if (existing == null) {
            RentFee rentFee = new RentFee();
            rentFee.setEmployeeId(employeeId);
            rentFee.setOccupancyHistoryId(representative.getOccupancyHistoryId());
            rentFee.setTargetYearMonth(targetYearMonth);
            rentFee.setAmount(totalAmount);
            rentFee.setCalculationBasis(basisBuilder.toString());
            rentFee.setStatus(RentFeeStatusConstant.UNCONFIRMED);
            rentFeeMapper.insert(rentFee);
        } else {
            existing.setOccupancyHistoryId(representative.getOccupancyHistoryId());
            existing.setAmount(totalAmount);
            existing.setCalculationBasis(basisBuilder.toString());
            rentFeeMapper.updateCalculation(existing);
        }
    }

    /**
     * 選択した寮費を確定する（02-1.3）。確定ごとに操作ログを1件記録する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RentFeeConfirmResultVO confirmRentFees(RentFeeConfirmDTO confirmDTO) {
        List<Long> ids = confirmDTO.getRentFeeIds();
        int confirmedCount = rentFeeMapper.confirmByIds(ids);

        for (Long id : ids) {
            RentFee rentFee = rentFeeMapper.selectById(id);
            if (rentFee != null && RentFeeStatusConstant.CONFIRMED.equals(rentFee.getStatus())) {
                recordConfirmLog(rentFee);
            }
        }

        return new RentFeeConfirmResultVO(confirmedCount);
    }

    /**
     * 確定済みの寮費を未確定に戻す（02-1.4）。操作ログを必ず記録する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockRentFee(Long id) {
        RentFee rentFee = findRentFeeOrThrow(id);
        if (!RentFeeStatusConstant.CONFIRMED.equals(rentFee.getStatus())) {
            throw new BusinessException(RentFeeMessageConstant.NOT_CONFIRMED_YET);
        }

        int updated = rentFeeMapper.unlockById(id);
        if (updated > 0) {
            recordUnlockLog(rentFee);
        }
    }

    private RentFee findRentFeeOrThrow(Long id) {
        RentFee rentFee = rentFeeMapper.selectById(id);
        if (rentFee == null) {
            throw new BusinessException(RentFeeMessageConstant.RENT_FEE_NOT_FOUND);
        }
        return rentFee;
    }

    private void recordConfirmLog(RentFee rentFee) {
        String employeeName = resolveEmployeeName(rentFee.getEmployeeId());
        String content = String.format(RentFeeMessageConstant.OPERATION_CONTENT_CONFIRM,
                rentFee.getTargetYearMonth(), rentFee.getAmount().toPlainString(), employeeName);
        operationLogService.record(OperationTypeConstant.RENT_FEE, "rent_fee", rentFee.getId(), content);
    }

    private void recordUnlockLog(RentFee rentFee) {
        String employeeName = resolveEmployeeName(rentFee.getEmployeeId());
        String content = String.format(RentFeeMessageConstant.OPERATION_CONTENT_UNLOCK,
                rentFee.getTargetYearMonth(), rentFee.getAmount().toPlainString(), employeeName);
        operationLogService.record(OperationTypeConstant.RENT_FEE, "rent_fee", rentFee.getId(), content);
    }

    private String resolveEmployeeName(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        return employee == null ? "" : employee.getEmployeeName();
    }
}
