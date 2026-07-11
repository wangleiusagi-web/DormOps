package com.dormops.project.service;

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

import java.math.BigDecimal;
import java.util.List;

/**
 * 入退寮管理業務インターフェース。
 */
public interface OccupancyHistoryService {

    /**
     * 入居履歴一覧をページングして取得する。
     */
    PageResult<OccupancyHistoryVO> getOccupancyHistoryList(OccupancyHistoryQueryDTO queryDTO);

    /**
     * 入居履歴詳細を取得する（2026-06-23追加）。存在しない場合は業務例外をスローする。
     */
    OccupancyHistoryVO getOccupancyHistoryDetail(Long id);

    /**
     * 入寮登録を行う。重複入居チェック・性別整合チェック・初回入寮日設定ロジックを適用する。
     */
    OccupancySaveResultVO createOccupancyHistory(OccupancyHistorySaveDTO saveDTO);

    /**
     * 退寮確定を行う。
     */
    CheckoutResultVO checkout(Long id, OccupancyCheckoutDTO checkoutDTO);

    /**
     * 長期利用者一覧を取得する。
     */
    List<LongTermResidentVO> getLongTermResidents(LongTermResidentQueryDTO queryDTO);

    /**
     * 当月の応収寮費合計をライブ集計して取得する（2026-06-24、06_課題一覧.md No.0043で追加）。
     */
    BigDecimal getMonthlyReceivableAmount();

    /**
     * 当月の応収寮費を入居者区分別にライブ集計して取得する（S02ダッシュボード円グラフ用、2026-06-27追加）。
     */
    List<MonthlyReceivableBreakdownVO> getMonthlyReceivableBreakdown();
}
