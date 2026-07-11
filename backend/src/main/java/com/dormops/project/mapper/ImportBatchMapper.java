package com.dormops.project.mapper;

import com.dormops.project.entity.ImportBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Excel取込バッチ永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface ImportBatchMapper {

    /**
     * 取込バッチを1件登録する。
     */
    int insert(ImportBatch importBatch);

    /**
     * バッチIDから1件取得する（論理削除済みは除外）。
     */
    ImportBatch selectById(@Param("id") Long id);

    /**
     * バッチのステータスを更新する。
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
