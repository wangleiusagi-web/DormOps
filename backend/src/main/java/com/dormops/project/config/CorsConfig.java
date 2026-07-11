package com.dormops.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * グローバルクロスオリジン設定クラス。
 * Vueフロントエンド（開発用Viteサーバー等、別オリジン）からのAPIアクセスを許可する。
 */
@Configuration
public class CorsConfig {

    /**
     * クロスオリジンリクエストを許可するフィルターを生成する。
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration configuration = new CorsConfiguration();
        // すべてのオリジンからのアクセスを許可する（資格情報付きリクエストにも対応するためパターン指定を使用）
        configuration.addAllowedOriginPattern("*");
        configuration.addAllowedHeader("*");
        configuration.addAllowedMethod("*");
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return new CorsFilter(source);
    }
}
