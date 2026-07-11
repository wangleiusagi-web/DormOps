package com.dormops.project.config;

import com.dormops.project.constant.AdminUserStatusConstant;
import com.dormops.project.entity.AdminUser;
import com.dormops.project.mapper.AdminUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * 初期管理者アカウント自動投入クラス。
 * アプリケーション起動時に{@code admin_user}の有効件数が0件の場合のみ、
 * 既定のログインID・ランダムな初期パスワード・表示名で1件を自動投入する。
 * パスワードハッシュをSQLファイルに平文由来の値として残さないための仕組みである。
 */
@Component
public class InitAdminUserRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(InitAdminUserRunner.class);

    /**
     * 初期パスワード生成に使用する文字集合。
     */
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    /**
     * 初期パスワードの文字数。
     */
    private static final int PASSWORD_LENGTH = 12;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Value("${dormops.admin.init-login-id}")
    private String initLoginId;

    @Value("${dormops.admin.init-display-name}")
    private String initDisplayName;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 起動時に呼び出される初期化処理。
     */
    @Override
    public void run(ApplicationArguments args) {
        long activeCount = adminUserMapper.countActive();
        if (activeCount > 0) {
            LOGGER.info("管理者ユーザーは既に{}件存在するため、初期データ投入をスキップします", activeCount);
            return;
        }

        String initPassword = generateRandomPassword();
        AdminUser adminUser = new AdminUser();
        adminUser.setLoginId(initLoginId);
        adminUser.setPasswordHash(passwordEncoder.encode(initPassword));
        adminUser.setDisplayName(initDisplayName);
        adminUser.setStatus(AdminUserStatusConstant.ENABLED);
        adminUserMapper.insert(adminUser);

        LOGGER.info("======================================================================");
        LOGGER.info("初期管理者アカウントを自動投入しました。下記の情報で動作確認を行ってください。");
        LOGGER.info("ログインID：{}", initLoginId);
        LOGGER.info("初期パスワード：{}", initPassword);
        LOGGER.info("このログは初回起動時のみ出力されます。安全な場所に控えてください。");
        LOGGER.info("======================================================================");
    }

    /**
     * 初期パスワードをランダムに生成する。
     */
    private String generateRandomPassword() {
        SecureRandom secureRandom = new SecureRandom();
        StringBuilder builder = new StringBuilder(PASSWORD_LENGTH);
        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            int index = secureRandom.nextInt(PASSWORD_CHARS.length());
            builder.append(PASSWORD_CHARS.charAt(index));
        }
        return builder.toString();
    }
}
