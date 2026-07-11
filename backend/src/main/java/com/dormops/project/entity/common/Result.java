package com.dormops.project.entity.common;

import com.dormops.project.constant.ResultCodeConstant;

import java.io.Serializable;

/**
 * 統一レスポンスエンティティ。
 * プロジェクト全体で {@code {code, msg, data}} 形式のレスポンスを返却するために使用する。
 *
 * @param <T> レスポンスデータの型（VOであること）
 */
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ステータスコード（200＝成功、その他＝失敗）。
     */
    private Integer code;

    /**
     * レスポンスメッセージ。
     */
    private String msg;

    /**
     * レスポンスデータ（VO）。
     */
    private T data;

    private Result() {
    }

    private Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 成功レスポンス（データなし）を生成する。
     */
    public static <T> Result<T> success() {
        return new Result<>(ResultCodeConstant.SUCCESS, ResultCodeConstant.SUCCESS_MSG, null);
    }

    /**
     * 成功レスポンス（データあり）を生成する。
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCodeConstant.SUCCESS, ResultCodeConstant.SUCCESS_MSG, data);
    }

    /**
     * 成功レスポンス（メッセージ・データ指定）を生成する。
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(ResultCodeConstant.SUCCESS, msg, data);
    }

    /**
     * 失敗レスポンス（既定のエラーコード・メッセージ指定）を生成する。
     */
    public static <T> Result<T> error(String msg) {
        return new Result<>(ResultCodeConstant.ERROR, msg, null);
    }

    /**
     * 失敗レスポンス（コード・メッセージ指定）を生成する。
     */
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
