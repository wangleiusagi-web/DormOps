package com.dormops.project.controller;

import com.dormops.project.constant.AuthConstant;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.LoginDTO;
import com.dormops.project.entity.vo.LoginVO;
import com.dormops.project.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 認証コントローラー。
 * ログイン・ログアウトのリクエストを受け取り、業務層を呼び出して結果を返却する。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * ログインAPI。
     * ログインID・パスワードによる管理者認証を行い、JWTトークンを発行する。
     *
     * @param loginDTO ログインリクエストパラメータ（loginId, password）
     * @return ログイン結果（token, displayName）
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success(AuthConstant.MSG_LOGIN_SUCCESS, loginVO);
    }

    /**
     * ログアウトAPI。
     * 現在のトークンをRedisブラックリストに登録し、以降使用できないようにする。
     *
     * @param authorizationHeader Authorizationヘッダー（Bearer {token}）
     * @return 処理結果
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(AuthConstant.AUTHORIZATION_HEADER) String authorizationHeader) {
        String token = authorizationHeader.startsWith(AuthConstant.TOKEN_PREFIX)
                ? authorizationHeader.substring(AuthConstant.TOKEN_PREFIX.length())
                : authorizationHeader;
        authService.logout(token);
        return Result.success(AuthConstant.MSG_LOGOUT_SUCCESS, null);
    }
}
