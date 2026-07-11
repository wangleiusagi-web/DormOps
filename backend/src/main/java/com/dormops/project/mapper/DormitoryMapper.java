package com.dormops.project.mapper;

import com.dormops.project.entity.Dormitory;
import com.dormops.project.entity.dto.DormitoryQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 寮永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface DormitoryMapper {

    /**
     * 検索条件に合致する寮の総件数を取得する。
     */
    long countByCondition(@Param("query") DormitoryQueryDTO query);

    /**
     * 検索条件に合致する寮一覧をページングして取得する。
     */
    List<Dormitory> selectByCondition(@Param("query") DormitoryQueryDTO query);

    /**
     * 寮IDから1件取得する（論理削除済みは除外）。
     */
    Dormitory selectById(@Param("id") Long id);

    /**
     * 寮を1件登録する。
     */
    int insert(Dormitory dormitory);

    /**
     * 寮を1件更新する。
     */
    int update(Dormitory dormitory);

    /**
     * 寮を1件論理削除する。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 当該寮に紐づく部屋を参照する有効な入居履歴の件数を取得する
     * （寮種別変更可否の判定に使用）。
     */
    long countOccupancyHistoryByDormitoryId(@Param("dormitoryId") Long dormitoryId);

    /**
     * 寮IDから現在日時点で有効な入居人数を取得する（occupancy_history.dormitory_idの
     * 冗長カラムを利用。2026-06-24、06_課題一覧.md No.0042で追加）。
     */
    long countActiveOccupantsByDormitoryId(@Param("dormitoryId") Long dormitoryId);
}
