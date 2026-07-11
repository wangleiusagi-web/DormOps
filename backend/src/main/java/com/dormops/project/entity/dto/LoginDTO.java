package com.dormops.project.entity.dto;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * ログインリクエストパラメータDTO。
 */
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ログインID（{@code admin_user.login_id}）。
     */
    @NotBlank(message = "ログインIDを入力してください")
    private String loginId;

    /**
     * パスワード（平文、サーバー側でハッシュ照合する）。
     */
    @NotBlank(message = "パスワードを入力してください")
    private String password;

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
