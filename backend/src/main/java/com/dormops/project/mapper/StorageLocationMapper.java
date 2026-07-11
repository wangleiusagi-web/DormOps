package com.dormops.project.mapper;

import com.dormops.project.entity.StorageLocation;
import com.dormops.project.entity.dto.StorageLocationQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 保管場所永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface StorageLocationMapper {

    /**
     * 検索条件に合致する保管場所の総件数を取得する。
     */
    long countByCondition(@Param("query") StorageLocationQueryDTO query);

    /**
     * 検索条件に合致する保管場所一覧をページングして取得する。
     */
    List<StorageLocation> selectByCondition(@Param("query") StorageLocationQueryDTO query);

    /**
     * 保管場所IDから1件取得する（論理削除済みは除外）。
     */
    StorageLocation selectById(@Param("id") Long id);

    /**
     * 保管場所を1件登録する。
     */
    int insert(StorageLocation storageLocation);

    /**
     * 保管場所を1件更新する。
     */
    int update(StorageLocation storageLocation);
}
