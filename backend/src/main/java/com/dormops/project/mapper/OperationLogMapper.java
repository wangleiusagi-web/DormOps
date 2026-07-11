package com.dormops.project.mapper;

import com.dormops.project.entity.OperationLog;
import com.dormops.project.entity.dto.OperationLogQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 操作ログ永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface OperationLogMapper {

    /**
     * 検索条件に合致する操作ログの総件数を取得する。
     */
    long countByCondition(@Param("query") OperationLogQueryDTO query);

    /**
     * 検索条件に合致する操作ログ一覧をページングして取得する。
     */
    List<OperationLog> selectByCondition(@Param("query") OperationLogQueryDTO query);

    /**
     * 操作ログを1件登録する。
     */
    int insert(OperationLog operationLog);
}
