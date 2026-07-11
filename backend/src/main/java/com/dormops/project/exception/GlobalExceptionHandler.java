package com.dormops.project.exception;

import com.dormops.project.constant.ResultCodeConstant;
import com.dormops.project.entity.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.validation.ConstraintViolationException;
import java.util.List;

/**
 * グローバル例外ハンドラー。
 * 各層でスローされた例外をここで一元的に捕捉し、統一レスポンス形式に変換する。
 * Exceptionの直接キャッチによる握り潰しは行わず、想定済みの例外型ごとに個別処理する。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 業務例外を処理する。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex) {
        LOGGER.warn("業務例外が発生しました：{}", ex.getMessage());
        return Result.error(ex.getCode(), ex.getMessage());
    }

    /**
     * {@code @RequestBody} のバリデーションエラー（{@code @Valid}）を処理する。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        String message = extractFirstFieldErrorMessage(ex.getBindingResult().getFieldErrors());
        LOGGER.warn("パラメータバリデーションエラーが発生しました：{}", message);
        return Result.error(ResultCodeConstant.ERROR, message);
    }

    /**
     * フォームバインド時のバリデーションエラーを処理する。
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException ex) {
        String message = extractFirstFieldErrorMessage(ex.getBindingResult().getFieldErrors());
        LOGGER.warn("パラメータバインドエラーが発生しました：{}", message);
        return Result.error(ResultCodeConstant.ERROR, message);
    }

    /**
     * パラメータ制約違反例外を処理する。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException ex) {
        LOGGER.warn("パラメータ制約違反が発生しました：{}", ex.getMessage());
        return Result.error(ResultCodeConstant.ERROR, ex.getMessage());
    }

    /**
     * アップロードファイルサイズ超過例外を処理する。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex) {
        LOGGER.warn("アップロードファイルサイズが上限を超えました：{}", ex.getMessage());
        return Result.error(ResultCodeConstant.ERROR, "アップロードファイルのサイズが上限を超えています");
    }

    /**
     * 想定外の例外を処理する（最終防壁）。
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntimeException(RuntimeException ex) {
        LOGGER.error("予期しないエラーが発生しました", ex);
        return Result.error(ResultCodeConstant.SERVER_ERROR, "サーバー内部エラーが発生しました");
    }

    /**
     * フィールドエラーリストの先頭メッセージを抽出する。
     */
    private String extractFirstFieldErrorMessage(List<FieldError> fieldErrors) {
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            return "リクエストパラメータが不正です";
        }
        return fieldErrors.get(0).getDefaultMessage();
    }
}
