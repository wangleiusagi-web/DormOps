package com.dormops.project.service.impl;

import com.dormops.project.constant.AdminUserStatusConstant;
import com.dormops.project.constant.AuthConstant;
import com.dormops.project.entity.AdminUser;
import com.dormops.project.entity.dto.LoginDTO;
import com.dormops.project.entity.vo.LoginVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.AdminUserMapper;
import com.dormops.project.service.AuthService;
import com.dormops.project.util.JwtUtil;
import com.dormops.project.util.RedisUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 認証業務実装クラス。
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * ログインID・パスワードによる管理者認証を行う。
     * 認証対象は{@code admin_user}テーブルであり、入居者データの{@code employee}とは無関係。
     */
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        AdminUser adminUser = adminUserMapper.selectByLoginId(loginDTO.getLoginId());
        if (adminUser == null || !AdminUserStatusConstant.ENABLED.equals(adminUser.getStatus())) {
            throw new BusinessException(401, AuthConstant.MSG_LOGIN_FAILED);
        }

        boolean passwordMatched = passwordEncoder.matches(loginDTO.getPassword(), adminUser.getPasswordHash());
        if (!passwordMatched) {
            throw new BusinessException(401, AuthConstant.MSG_LOGIN_FAILED);
        }

        String token = jwtUtil.generateToken(adminUser.getId(), adminUser.getLoginId());
        return new LoginVO(token, adminUser.getDisplayName());
    }

    /**
     * ログアウト処理。トークンの残り有効期限分だけRedisブラックリストに登録し、
     * 以降の認証チェックで無効なトークンとして扱われるようにする。
     */
    @Override
    public void logout(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        Claims claims = jwtUtil.parseToken(token);
        Long remainingMillis = jwtUtil.getRemainingMillis(claims);
        if (remainingMillis > 0) {
            redisUtil.set(AuthConstant.BLACKLIST_KEY_PREFIX + token, true, remainingMillis, TimeUnit.MILLISECONDS);
        }
    }
}
