package com.dormops.project.service;

import com.dormops.project.entity.dto.LoginDTO;
import com.dormops.project.entity.vo.LoginVO;

/**
 * 認証業務インターフェース。
 */
public interface AuthService {

    /**
     * ログインID・パスワードによる管理者認証を行い、JWTトークンを発行する。
     *
     * @param loginDTO ログインリクエストパラメータ
     * @return ログイン結果VO（トークン・表示名）
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * ログアウト処理を行う。トークンの残り有効期限分だけRedisブラックリストに登録する。
     *
     * @param token 現在のリクエストで使用されているJWTトークン
     */
    void logout(String token);
}
