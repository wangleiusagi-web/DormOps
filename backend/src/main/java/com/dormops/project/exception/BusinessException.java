package com.dormops.project.exception;

import com.dormops.project.constant.ResultCodeConstant;

/**
 * 業務例外クラス。
 * 業務ロジック上の制約違反（バリデーションエラー・整合性エラー等）を表現するために
 * Service層から手動でスローする。グローバル例外ハンドラーで統一的に捕捉し、
 * {@code Result.error()} 形式のレスポンスに変換する。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * レスポンスとして返却するステータスコード。
     */
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCodeConstant.ERROR;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
