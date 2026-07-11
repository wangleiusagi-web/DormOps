package com.dormops.project.config;

import com.dormops.project.constant.AuthConstant;
import com.dormops.project.util.JwtUtil;
import com.dormops.project.util.RedisUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT認証インターセプター。
 * ログイン・ログアウト等の公開エンドポイントを除く全APIに対して、
 * {@code Authorization: Bearer {token}} ヘッダーの検証を行う。
 * 検証失敗時は {@code 401} を直接返却する。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthInterceptor.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * コントローラー実行前にトークンを検証する。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = extractToken(request);
        if (token == null) {
            writeUnauthorizedResponse(response, AuthConstant.MSG_TOKEN_MISSING);
            return false;
        }

        if (redisUtil.hasKey(AuthConstant.BLACKLIST_KEY_PREFIX + token)) {
            writeUnauthorizedResponse(response, AuthConstant.MSG_TOKEN_INVALID);
            return false;
        }

        try {
            Claims claims = jwtUtil.parseToken(token);
            Long adminUserId = jwtUtil.getAdminUserId(claims);
            request.setAttribute(AuthConstant.REQUEST_ATTR_ADMIN_USER_ID, adminUserId);
            return true;
        } catch (JwtException ex) {
            LOGGER.warn("JWTトークンの検証に失敗しました：{}", ex.getMessage());
            writeUnauthorizedResponse(response, AuthConstant.MSG_TOKEN_INVALID);
            return false;
        }
    }

    /**
     * リクエストヘッダーからトークン文字列を抽出する。
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(AuthConstant.AUTHORIZATION_HEADER);
        if (header == null || !header.startsWith(AuthConstant.TOKEN_PREFIX)) {
            return null;
        }
        return header.substring(AuthConstant.TOKEN_PREFIX.length());
    }

    /**
     * 401レスポンスを直接書き込む（統一レスポンス形式 {@code {code, msg, data}}）。
     */
    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        String body = String.format("{\"code\":401,\"msg\":\"%s\",\"data\":null}", message);
        response.getWriter().write(body);
    }
}
