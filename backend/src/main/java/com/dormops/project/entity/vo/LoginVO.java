package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * ログイン成功レスポンスVO。
 */
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 認証トークン（JWT）。
     */
    private String token;

    /**
     * ログイン者氏名（{@code admin_user.display_name}）。
     */
    private String displayName;

    public LoginVO() {
    }

    public LoginVO(String token, String displayName) {
        this.token = token;
        this.displayName = displayName;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
