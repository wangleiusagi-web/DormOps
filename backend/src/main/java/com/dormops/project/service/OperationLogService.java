package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.OperationLogQueryDTO;
import com.dormops.project.entity.vo.OperationLogVO;

/**
 * 操作ログ業務インターフェース。
 * 一覧取得に加え、他モジュール（入退寮等）から共通的に呼び出される記録用メソッドを提供する。
 */
public interface OperationLogService {

    /**
     * 操作ログ一覧をページングして取得する。
     *
     * @param queryDTO 検索条件（operationType, page, size）
     * @return ページング結果
     */
    PageResult<OperationLogVO> getOperationLogList(OperationLogQueryDTO queryDTO);

    /**
     * 操作ログを1件記録する。
     *
     * @param operationType    操作種別（0=入退寮, 1=寮費決定, 2=備品処理）
     * @param targetTable      対象テーブル名
     * @param targetId         対象データID
     * @param operationContent 操作内容（変更前後の値等）
     */
    void record(Integer operationType, String targetTable, Long targetId, String operationContent);

    /**
     * 現在認証中の管理者ユーザーの表示名を解決する（未認証の場合は既定値）。
     * Excel取込バッチの{@code operator}列等、他モジュールからも共通的に利用する。
     *
     * @return 操作者の表示名
     */
    String resolveCurrentOperatorName();
}
