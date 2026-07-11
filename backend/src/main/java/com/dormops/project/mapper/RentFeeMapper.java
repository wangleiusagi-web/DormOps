package com.dormops.project.mapper;

import com.dormops.project.entity.RentFee;
import com.dormops.project.entity.dto.RentFeeQueryDTO;
import com.dormops.project.entity.vo.OccupancySegmentVO;
import com.dormops.project.entity.vo.RentFeeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 寮費永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジック（算定アルゴリズムの集計等）は含まない。
 */
@Mapper
public interface RentFeeMapper {

    /**
     * 検索条件に合致する寮費一覧を取得する（社員名・寮名称・部屋名称を結合）。
     * 対象年月単位の参照運用のためページングは行わない。
     */
    List<RentFeeVO> selectByCondition(@Param("query") RentFeeQueryDTO query);

    /**
     * 寮費IDから1件取得する（論理削除済みは除外）。
     */
    RentFee selectById(@Param("id") Long id);

    /**
     * 社員ID・対象年月から有効な寮費を1件取得する（算定時の重複判定・更新対象特定に使用）。
     */
    RentFee selectByEmployeeAndMonth(@Param("employeeId") Long employeeId,
                                      @Param("targetYearMonth") String targetYearMonth);

    /**
     * 対象年月と重複する入居履歴の区間一覧を取得する（02-1.2の算定アルゴリズムの基礎データ）。
     * 社員・寮名称・部屋名称・日額基準料金・重複在籍日数を結合・算出して返す。
     */
    List<OccupancySegmentVO> selectOverlappingSegmentsForMonth(@Param("targetYearMonth") String targetYearMonth);

    /**
     * 寮費を1件登録する。
     */
    int insert(RentFee rentFee);

    /**
     * 寮費の算出金額・算出根拠・算定根拠入居履歴IDを更新する（再算定時、未確定レコードのみ対象）。
     */
    int updateCalculation(RentFee rentFee);

    /**
     * 寮費IDのリストに対し確定ステータス（1=確定）に一括更新する。
     */
    int confirmByIds(@Param("ids") List<Long> ids);

    /**
     * 寮費IDの確定ステータスを未確定（0）に戻す。
     */
    int unlockById(@Param("id") Long id);
}
