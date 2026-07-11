package com.dormops.project.service.impl;

import com.dormops.project.constant.OccupancyMessageConstant;
import com.dormops.project.constant.OperationTypeConstant;
import com.dormops.project.constant.ResultCodeConstant;
import com.dormops.project.entity.Dormitory;
import com.dormops.project.entity.Employee;
import com.dormops.project.entity.OccupancyHistory;
import com.dormops.project.entity.Room;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.LongTermResidentQueryDTO;
import com.dormops.project.entity.dto.OccupancyCheckoutDTO;
import com.dormops.project.entity.dto.OccupancyHistoryQueryDTO;
import com.dormops.project.entity.dto.OccupancyHistorySaveDTO;
import com.dormops.project.entity.vo.CheckoutResultVO;
import com.dormops.project.entity.vo.LongTermResidentVO;
import com.dormops.project.entity.vo.MonthlyReceivableBreakdownVO;
import com.dormops.project.entity.vo.OccupancyHistoryVO;
import com.dormops.project.entity.vo.OccupancySaveResultVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.DormitoryMapper;
import com.dormops.project.mapper.EmployeeMapper;
import com.dormops.project.mapper.OccupancyHistoryMapper;
import com.dormops.project.mapper.RoomMapper;
import com.dormops.project.service.OccupancyHistoryService;
import com.dormops.project.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * 入退寮管理業務実装クラス。
 * 02_業務ロジック詳細設計書.md の入退寮バリデーション・初回入寮日管理ロジックを実装する。
 */
@Service
public class OccupancyHistoryServiceImpl implements OccupancyHistoryService {

    @Autowired
    private OccupancyHistoryMapper occupancyHistoryMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private DormitoryMapper dormitoryMapper;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 入居履歴一覧をページングして取得する。
     */
    @Override
    public PageResult<OccupancyHistoryVO> getOccupancyHistoryList(OccupancyHistoryQueryDTO queryDTO) {
        long total = occupancyHistoryMapper.countByCondition(queryDTO);
        List<OccupancyHistoryVO> list = occupancyHistoryMapper.selectByCondition(queryDTO);
        return new PageResult<>(total, list);
    }

    /**
     * 入居履歴詳細を取得する。存在しない・論理削除済みの場合は404相当の業務例外をスローする。
     */
    @Override
    public OccupancyHistoryVO getOccupancyHistoryDetail(Long id) {
        OccupancyHistoryVO occupancyHistoryVO = occupancyHistoryMapper.selectVOById(id);
        if (occupancyHistoryVO == null) {
            throw new BusinessException(ResultCodeConstant.NOT_FOUND, OccupancyMessageConstant.OCCUPANCY_NOT_FOUND);
        }
        return occupancyHistoryVO;
    }

    /**
     * 入寮登録を行う。同一社員の期間重複チェック、性別と寮種別の整合チェックを行い、
     * 日本社員かつ初回入寮日未設定の場合は今回の入寮日を初回入寮日として設定する。
     * 部屋の定員（{@code room.capacity}）は強制制約ではないため、同一部屋への複数人の
     * 同時入居（定員超過を含む）を許可し、重複チェックは行わない（2026-06-23、
     * 06_課題一覧.md No.27。実際の寮では部屋数不足により定員超を許容する運用がある）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OccupancySaveResultVO createOccupancyHistory(OccupancyHistorySaveDTO saveDTO) {
        Employee employee = findEmployeeOrThrow(saveDTO.getEmployeeId());
        Room room = findRoomOrThrow(saveDTO.getRoomId());
        Dormitory dormitory = findDormitoryOrThrow(room.getDormitoryId());

        validateGenderDormitoryTypeMatch(employee, dormitory);
        validateNoEmployeeOverlap(saveDTO.getEmployeeId(), saveDTO.getMoveInDate(), null, null);

        OccupancyHistory occupancyHistory = buildOccupancyHistory(saveDTO, dormitory.getId());
        occupancyHistoryMapper.insert(occupancyHistory);

        LocalDate firstDormitoryDate = applyFirstDormitoryDateIfNeeded(employee, saveDTO.getMoveInDate());

        recordMoveInLog(occupancyHistory, employee, dormitory, room);
        return new OccupancySaveResultVO(occupancyHistory.getId(), firstDormitoryDate);
    }

    /**
     * 退寮確定を行う。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckoutResultVO checkout(Long id, OccupancyCheckoutDTO checkoutDTO) {
        OccupancyHistory occupancyHistory = findOccupancyOrThrow(id);
        validateNotAlreadyMovedOut(occupancyHistory);
        validateMoveOutDateAfterMoveIn(occupancyHistory.getMoveInDate(), checkoutDTO.getMoveOutDate());

        occupancyHistoryMapper.checkout(id, checkoutDTO.getMoveOutDate(), checkoutDTO.getMoveOutReason());
        recordMoveOutLog(occupancyHistory, checkoutDTO);
        return new CheckoutResultVO(id);
    }

    /**
     * 長期利用者一覧を取得する。基準年数×365を基準日数として判定する。
     */
    @Override
    public List<LongTermResidentVO> getLongTermResidents(LongTermResidentQueryDTO queryDTO) {
        long thresholdDays = (long) queryDTO.getThresholdYears() * 365;
        List<LongTermResidentVO> residents = occupancyHistoryMapper.selectLongTermResidents(thresholdDays);
        return residents == null ? Collections.emptyList() : residents;
    }

    /**
     * 当月の応収寮費合計をライブ集計して取得する（02-1.2の算定アルゴリズムをその場で適用、No.0043）。
     */
    @Override
    public BigDecimal getMonthlyReceivableAmount() {
        return occupancyHistoryMapper.selectMonthlyReceivableAmount();
    }

    /**
     * 当月の応収寮費を入居者区分別にライブ集計して取得する（S02ダッシュボード円グラフ用、2026-06-27追加）。
     */
    @Override
    public List<MonthlyReceivableBreakdownVO> getMonthlyReceivableBreakdown() {
        return occupancyHistoryMapper.selectMonthlyReceivableBreakdown();
    }

    /**
     * 性別と寮種別の整合をチェックする（02-2.3）。
     */
    private void validateGenderDormitoryTypeMatch(Employee employee, Dormitory dormitory) {
        if (!employee.getGender().equals(dormitory.getDormitoryType())) {
            throw new BusinessException(OccupancyMessageConstant.GENDER_DORMITORY_TYPE_MISMATCH);
        }
    }

    /**
     * 同一社員の期間重複をチェックする（02-2.2）。
     */
    private void validateNoEmployeeOverlap(Long employeeId, LocalDate moveInDate, LocalDate moveOutDate, Long excludeId) {
        long overlapCount = occupancyHistoryMapper.countOverlapByEmployee(employeeId, moveInDate, moveOutDate, excludeId);
        if (overlapCount > 0) {
            throw new BusinessException(OccupancyMessageConstant.EMPLOYEE_OVERLAP);
        }
    }

    /**
     * 退寮日が入寮日以降であることをチェックする。
     */
    private void validateMoveOutDateAfterMoveIn(LocalDate moveInDate, LocalDate moveOutDate) {
        if (moveOutDate.isBefore(moveInDate)) {
            throw new BusinessException(OccupancyMessageConstant.MOVE_OUT_DATE_BEFORE_MOVE_IN);
        }
    }

    /**
     * 既に退寮済みでないことをチェックする。
     */
    private void validateNotAlreadyMovedOut(OccupancyHistory occupancyHistory) {
        if (occupancyHistory.getMoveOutDate() != null) {
            throw new BusinessException(OccupancyMessageConstant.ALREADY_MOVED_OUT);
        }
    }

    /**
     * 初回入寮日が未設定の場合のみ、今回の入寮日を初回入寮日として設定する（02-3.1）。
     * 入居者区分を問わず適用する（2026-06-25修正。旧版は日本社員限定だったが、中国出張社員にも
     * 設定可能にすべきとユーザーが判断したため変更。長期利用者判定（02-3.2、S12）は引き続き
     * 日本社員のみを対象とする業務スコープ上の意図的な限定であり、本フィールド自体の適用範囲とは別）。
     *
     * @return 新規設定された場合は設定値、それ以外はnull（レスポンスでは新規設定時のみ返却する）
     */
    private LocalDate applyFirstDormitoryDateIfNeeded(Employee employee, LocalDate moveInDate) {
        boolean notSetYet = employee.getFirstDormitoryDate() == null;
        if (notSetYet) {
            employeeMapper.updateFirstDormitoryDate(employee.getId(), moveInDate);
            return moveInDate;
        }
        return null;
    }

    /**
     * DTOから入居履歴エンティティを構築する。
     */
    private OccupancyHistory buildOccupancyHistory(OccupancyHistorySaveDTO saveDTO, Long dormitoryId) {
        OccupancyHistory occupancyHistory = new OccupancyHistory();
        occupancyHistory.setEmployeeId(saveDTO.getEmployeeId());
        occupancyHistory.setDormitoryId(dormitoryId);
        occupancyHistory.setRoomId(saveDTO.getRoomId());
        occupancyHistory.setMoveInDate(saveDTO.getMoveInDate());
        return occupancyHistory;
    }

    /**
     * 入寮登録の操作ログを記録する。
     */
    private void recordMoveInLog(OccupancyHistory occupancyHistory, Employee employee, Dormitory dormitory, Room room) {
        String content = String.format(OccupancyMessageConstant.OPERATION_CONTENT_MOVE_IN,
                employee.getEmployeeName(), dormitory.getDormitoryName(), room.getRoomName());
        operationLogService.record(OperationTypeConstant.OCCUPANCY, "occupancy_history", occupancyHistory.getId(), content);
    }

    /**
     * 退寮確定の操作ログを記録する。
     */
    private void recordMoveOutLog(OccupancyHistory occupancyHistory, OccupancyCheckoutDTO checkoutDTO) {
        Employee employee = employeeMapper.selectById(occupancyHistory.getEmployeeId());
        String employeeName = employee == null ? "" : employee.getEmployeeName();
        String reason = checkoutDTO.getMoveOutReason() == null
                ? OccupancyMessageConstant.MOVE_OUT_REASON_NONE
                : checkoutDTO.getMoveOutReason();
        String content = String.format(OccupancyMessageConstant.OPERATION_CONTENT_MOVE_OUT,
                employeeName, checkoutDTO.getMoveOutDate(), reason);
        operationLogService.record(OperationTypeConstant.OCCUPANCY, "occupancy_history", occupancyHistory.getId(), content);
    }

    private Employee findEmployeeOrThrow(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new BusinessException(OccupancyMessageConstant.EMPLOYEE_NOT_FOUND);
        }
        return employee;
    }

    private Room findRoomOrThrow(Long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BusinessException(OccupancyMessageConstant.ROOM_NOT_FOUND);
        }
        return room;
    }

    private Dormitory findDormitoryOrThrow(Long dormitoryId) {
        Dormitory dormitory = dormitoryMapper.selectById(dormitoryId);
        if (dormitory == null) {
            throw new BusinessException(OccupancyMessageConstant.DORMITORY_NOT_FOUND);
        }
        return dormitory;
    }

    private OccupancyHistory findOccupancyOrThrow(Long id) {
        OccupancyHistory occupancyHistory = occupancyHistoryMapper.selectById(id);
        if (occupancyHistory == null) {
            throw new BusinessException(OccupancyMessageConstant.OCCUPANCY_NOT_FOUND);
        }
        return occupancyHistory;
    }
}
