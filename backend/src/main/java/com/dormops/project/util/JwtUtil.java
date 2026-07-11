package com.dormops.project.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWTトークンの発行・解析ユーティリティクラス。
 * ペイロードには {@code adminUserId}・{@code loginId}・{@code exp} を含める
 * （`03_API仕様書.md` ログイン節の認証方式に対応）。
 */
@Component
public class JwtUtil {

    /**
     * JWT署名鍵（application.ymlより注入）。
     */
    @Value("${dormops.jwt.secret}")
    private String secret;

    /**
     * トークン有効期限（ミリ秒、application.ymlより注入）。
     */
    @Value("${dormops.jwt.expire-millis}")
    private Long expireMillis;

    private static final String CLAIM_ADMIN_USER_ID = "adminUserId";

    private static final String CLAIM_LOGIN_ID = "loginId";

    /**
     * 管理者ユーザー情報からJWTトークンを生成する。
     *
     * @param adminUserId 管理者ユーザーID
     * @param loginId     ログインID
     * @return JWTトークン文字列
     */
    public String generateToken(Long adminUserId, String loginId) {
        Date now = new Date();
        Date expireAt = new Date(now.getTime() + expireMillis);

        Map<String, Object> claims = new HashMap<>(4);
        claims.put(CLAIM_ADMIN_USER_ID, adminUserId);
        claims.put(CLAIM_LOGIN_ID, loginId);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expireAt)
                .signWith(buildSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * トークンを解析しClaimsを取得する。署名不正・期限切れの場合は例外をスローする。
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(buildSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * トークンから管理者ユーザーIDを取得する。
     */
    public Long getAdminUserId(Claims claims) {
        Number adminUserId = (Number) claims.get(CLAIM_ADMIN_USER_ID);
        return adminUserId == null ? null : adminUserId.longValue();
    }

    /**
     * トークンからログインIDを取得する。
     */
    public String getLoginId(Claims claims) {
        return (String) claims.get(CLAIM_LOGIN_ID);
    }

    /**
     * トークンの残り有効期限（ミリ秒）を算出する。Redisブラックリスト登録時のTTLに使用する。
     */
    public Long getRemainingMillis(Claims claims) {
        Date expiration = claims.getExpiration();
        long remaining = expiration.getTime() - System.currentTimeMillis();
        return Math.max(remaining, 0L);
    }

    /**
     * 設定ファイルの秘密鍵文字列から署名鍵を構築する。
     */
    private Key buildSignKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
