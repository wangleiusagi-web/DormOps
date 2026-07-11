package com.dormops.project.mapper;

import com.dormops.project.entity.ImportError;
import com.dormops.project.entity.vo.ExcelImportErrorVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Excel取込エラー永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface ImportErrorMapper {

    /**
     * 取込エラーを一括登録する（バッチ検証実行時に使用）。
     */
    int insertBatch(@Param("list") List<ImportError> list);

    /**
     * バッチIDに紐づく取込エラー一覧を取得する。
     */
    List<ExcelImportErrorVO> selectByBatchId(@Param("importBatchId") Long importBatchId);

    /**
     * バッチIDに紐づく取込エラーの総件数を取得する。
     */
    long countByBatchId(@Param("importBatchId") Long importBatchId);

    /**
     * バッチIDに紐づく取込エラーを一括で論理削除する（再検証時に古いエラーを退避するために使用）。
     */
    int deleteByBatchId(@Param("importBatchId") Long importBatchId);
}
