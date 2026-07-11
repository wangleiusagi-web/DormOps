package com.dormops.project.mapper;

import com.dormops.project.entity.DormitoryCost;
import com.dormops.project.entity.dto.DormitoryCostQueryDTO;
import com.dormops.project.entity.vo.DormitoryCostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 寮コスト永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface DormitoryCostMapper {

    /**
     * 検索条件に合致する寮コストの総件数を取得する。
     */
    long countByCondition(@Param("query") DormitoryCostQueryDTO query);

    /**
     * 検索条件に合致する寮コスト一覧をページングして取得する（寮名称を結合）。
     */
    List<DormitoryCostVO> selectByCondition(@Param("query") DormitoryCostQueryDTO query);

    /**
     * 寮コストIDから1件取得する（論理削除済みは除外）。
     */
    DormitoryCost selectById(@Param("id") Long id);

    /**
     * 寮コストIDから1件取得する（寮名称を結合、詳細取得API用）。
     */
    DormitoryCostVO selectVOById(@Param("id") Long id);

    /**
     * 同一寮・同一対象年月の有効な寮コストの件数を取得する（一意制約の事前チェック用）。
     *
     * @param excludeId 自分自身を除外するための寮コストID（新規登録時はnull）
     */
    long countByDormitoryAndMonth(@Param("dormitoryId") Long dormitoryId,
                                   @Param("targetYearMonth") String targetYearMonth,
                                   @Param("excludeId") Long excludeId);

    /**
     * 寮コストを1件登録する。
     */
    int insert(DormitoryCost dormitoryCost);

    /**
     * 寮コストを1件更新する。
     */
    int update(DormitoryCost dormitoryCost);

    /**
     * 寮コストを1件論理削除する。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 当月（対象年月）の全寮の合計金額（rent+managementFee+electricityFee+waterFee+otherFee）を
     * ライブ集計する（S02ダッシュボードKPI「当月の寮の総コスト」用、2026-06-24、06_課題一覧.md No.0048）。
     */
    BigDecimal selectMonthlyTotalAmount(@Param("targetYearMonth") String targetYearMonth);
}
