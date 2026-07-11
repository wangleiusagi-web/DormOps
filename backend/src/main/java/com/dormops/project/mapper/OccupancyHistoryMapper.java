package com.dormops.project.mapper;

import com.dormops.project.entity.OccupancyHistory;
import com.dormops.project.entity.dto.OccupancyHistoryQueryDTO;
import com.dormops.project.entity.vo.LongTermResidentVO;
import com.dormops.project.entity.vo.OccupancyHistoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.dormops.project.entity.vo.MonthlyReceivableBreakdownVO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 入居履歴永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface OccupancyHistoryMapper {

    /**
     * 検索条件に合致する入居履歴の総件数を取得する。
     */
    long countByCondition(@Param("query") OccupancyHistoryQueryDTO query);

    /**
     * 検索条件に合致する入居履歴一覧をページングして取得する（社員名・寮名・部屋名を結合）。
     */
    List<OccupancyHistoryVO> selectByCondition(@Param("query") OccupancyHistoryQueryDTO query);

    /**
     * 入居履歴IDから1件取得する（論理削除済みは除外）。
     */
    OccupancyHistory selectById(@Param("id") Long id);

    /**
     * 入居履歴IDから1件取得する（社員名・寮名・部屋名を結合、2026-06-23追加）。
     * 入居履歴詳細取得APIで使用する。論理削除済みは除外する。
     */
    OccupancyHistoryVO selectVOById(@Param("id") Long id);

    /**
     * 同一社員について期間が重複する有効な入居履歴の件数を取得する（02-2.2の重複チェック）。
     *
     * @param excludeId 自分自身を除外するための入居履歴ID（新規登録時はnull）
     */
    long countOverlapByEmployee(@Param("employeeId") Long employeeId,
                                 @Param("moveInDate") LocalDate moveInDate,
                                 @Param("moveOutDate") LocalDate moveOutDate,
                                 @Param("excludeId") Long excludeId);

    /**
     * 入居履歴を1件登録する。
     */
    int insert(OccupancyHistory occupancyHistory);

    /**
     * 退寮確定（退寮日・退寮理由の更新）を行う。
     */
    int checkout(@Param("id") Long id,
                 @Param("moveOutDate") LocalDate moveOutDate,
                 @Param("moveOutReason") String moveOutReason);

    /**
     * 長期利用者一覧を取得する（02-3.2の判定ロジックに対応）。
     *
     * @param thresholdDays 基準日数（基準年数×365）
     */
    List<LongTermResidentVO> selectLongTermResidents(@Param("thresholdDays") long thresholdDays);

    /**
     * 当月の応収寮費合計をライブ集計する（2026-06-24、06_課題一覧.md No.0043で追加）。
     * 確定済み{@code rent_fee}レコードには依存せず、02_業務ロジック詳細設計書1.2節の算定アルゴリズム
     * （{@code room.daily_base_rent}×当月との重複在籍日数）をその場でSUMする表示専用の値。
     */
    BigDecimal selectMonthlyReceivableAmount();

    /**
     * 当月の応収寮費を入居者区分別にライブ集計する（S02ダッシュボード円グラフ用、2026-06-27追加）。
     * {@link #selectMonthlyReceivableAmount}と同アルゴリズムを{@code employee_type}ごとにGROUP BYしたもの。
     */
    List<MonthlyReceivableBreakdownVO> selectMonthlyReceivableBreakdown();
}
