package com.dormops.project.service.impl;

import com.dormops.project.constant.DormitoryCostMessageConstant;
import com.dormops.project.entity.DormitoryCost;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.DormitoryCostQueryDTO;
import com.dormops.project.entity.dto.DormitoryCostSaveDTO;
import com.dormops.project.entity.vo.DormitoryCostVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.DormitoryCostMapper;
import com.dormops.project.mapper.DormitoryMapper;
import com.dormops.project.service.DormitoryCostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * 寮コスト管理業務実装クラス。
 * 02_業務ロジック詳細設計書.md 7節の寮コスト管理ロジックを実装する。
 */
@Service
public class DormitoryCostServiceImpl implements DormitoryCostService {

    @Autowired
    private DormitoryCostMapper dormitoryCostMapper;

    @Autowired
    private DormitoryMapper dormitoryMapper;

    /**
     * 寮コスト一覧をページングして取得する。
     */
    @Override
    public PageResult<DormitoryCostVO> getDormitoryCostList(DormitoryCostQueryDTO queryDTO) {
        long total = dormitoryCostMapper.countByCondition(queryDTO);
        List<DormitoryCostVO> list = dormitoryCostMapper.selectByCondition(queryDTO);
        return new PageResult<>(total, list);
    }

    /**
     * 寮コスト詳細を取得する。存在しない場合は業務例外をスローする。
     */
    @Override
    public DormitoryCostVO getDormitoryCostDetail(Long id) {
        DormitoryCostVO vo = dormitoryCostMapper.selectVOById(id);
        if (vo == null) {
            throw new BusinessException(DormitoryCostMessageConstant.DORMITORY_COST_NOT_FOUND);
        }
        return vo;
    }

    /**
     * 寮コストを新規登録する。寮の存在チェック・同一寮＋同一対象年月の重複チェックを行う（7.2節）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDormitoryCost(DormitoryCostSaveDTO saveDTO) {
        validateDormitoryExists(saveDTO.getDormitoryId());
        validateNoDuplicateMonth(saveDTO.getDormitoryId(), saveDTO.getTargetYearMonth(), null);

        DormitoryCost dormitoryCost = new DormitoryCost();
        dormitoryCost.setDormitoryId(saveDTO.getDormitoryId());
        dormitoryCost.setTargetYearMonth(saveDTO.getTargetYearMonth());
        copyAmountFields(saveDTO, dormitoryCost);
        dormitoryCostMapper.insert(dormitoryCost);
        return dormitoryCost.getId();
    }

    /**
     * 寮コストを更新する。寮・対象年月は一意制約のため変更不可とし、既存値をそのまま維持する
     * （リクエストに含まれていても無視する。7.2節）。金額項目・備考のみ更新する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDormitoryCost(Long id, DormitoryCostSaveDTO saveDTO) {
        DormitoryCost existing = findDormitoryCostOrThrow(id);

        DormitoryCost dormitoryCost = new DormitoryCost();
        dormitoryCost.setId(id);
        dormitoryCost.setDormitoryId(existing.getDormitoryId());
        dormitoryCost.setTargetYearMonth(existing.getTargetYearMonth());
        copyAmountFields(saveDTO, dormitoryCost);
        dormitoryCostMapper.update(dormitoryCost);
    }

    /**
     * 寮コストを論理削除する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDormitoryCost(Long id) {
        findDormitoryCostOrThrow(id);
        dormitoryCostMapper.deleteById(id);
    }

    /**
     * 当月の全寮の合計金額をライブ集計して取得する（7.4節）。
     */
    @Override
    public BigDecimal getMonthlyTotalAmount() {
        String currentYearMonth = YearMonth.now().toString();
        return dormitoryCostMapper.selectMonthlyTotalAmount(currentYearMonth);
    }

    /**
     * 寮が存在するかを検証する。
     */
    private void validateDormitoryExists(Long dormitoryId) {
        if (dormitoryMapper.selectById(dormitoryId) == null) {
            throw new BusinessException(DormitoryCostMessageConstant.DORMITORY_NOT_FOUND);
        }
    }

    /**
     * 同一寮・同一対象年月の有効な寮コストが既に存在しないことを検証する。
     */
    private void validateNoDuplicateMonth(Long dormitoryId, String targetYearMonth, Long excludeId) {
        long count = dormitoryCostMapper.countByDormitoryAndMonth(dormitoryId, targetYearMonth, excludeId);
        if (count > 0) {
            throw new BusinessException(DormitoryCostMessageConstant.DUPLICATE_DORMITORY_MONTH);
        }
    }

    /**
     * 寮コストIDから有効な寮コストを取得する。存在しない場合は業務例外をスローする。
     */
    private DormitoryCost findDormitoryCostOrThrow(Long id) {
        DormitoryCost dormitoryCost = dormitoryCostMapper.selectById(id);
        if (dormitoryCost == null) {
            throw new BusinessException(DormitoryCostMessageConstant.DORMITORY_COST_NOT_FOUND);
        }
        return dormitoryCost;
    }

    /**
     * DTOの金額項目・備考をエンティティにコピーする（dormitoryId・targetYearMonthは対象外）。
     */
    private void copyAmountFields(DormitoryCostSaveDTO saveDTO, DormitoryCost dormitoryCost) {
        dormitoryCost.setRent(saveDTO.getRent());
        dormitoryCost.setManagementFee(saveDTO.getManagementFee());
        dormitoryCost.setElectricityFee(saveDTO.getElectricityFee());
        dormitoryCost.setWaterFee(saveDTO.getWaterFee());
        dormitoryCost.setOtherFee(saveDTO.getOtherFee());
        dormitoryCost.setRemark(saveDTO.getRemark());
    }
}
