package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.DormitoryCostQueryDTO;
import com.dormops.project.entity.dto.DormitoryCostSaveDTO;
import com.dormops.project.entity.vo.DormitoryCostVO;

import java.math.BigDecimal;

/**
 * 寮コスト管理業務インターフェース。
 */
public interface DormitoryCostService {

    /**
     * 寮コスト一覧をページングして取得する。
     */
    PageResult<DormitoryCostVO> getDormitoryCostList(DormitoryCostQueryDTO queryDTO);

    /**
     * 寮コスト詳細を取得する。
     */
    DormitoryCostVO getDormitoryCostDetail(Long id);

    /**
     * 寮コストを新規登録する。同一寮・同一対象年月の組が既に存在する場合は業務例外をスローする。
     *
     * @return 新規登録した寮コストID
     */
    Long createDormitoryCost(DormitoryCostSaveDTO saveDTO);

    /**
     * 寮コストを更新する。寮・対象年月は変更不可（リクエストの値は無視し、既存値を維持する）。
     */
    void updateDormitoryCost(Long id, DormitoryCostSaveDTO saveDTO);

    /**
     * 寮コストを論理削除する。
     */
    void deleteDormitoryCost(Long id);

    /**
     * 当月の全寮の合計金額をライブ集計して取得する（S02ダッシュボードKPI用）。
     */
    BigDecimal getMonthlyTotalAmount();
}
