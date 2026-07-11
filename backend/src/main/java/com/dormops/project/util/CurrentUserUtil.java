package com.dormops.project.util;

import com.dormops.project.constant.AuthConstant;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 現在のリクエストに紐づく認証済み管理者ユーザー情報を取得するユーティリティクラス。
 * {@link com.dormops.project.config.AuthInterceptor} がRequestスコープに格納した
 * 管理者ユーザーIDを取得する。操作者氏名の解決はService層が個別に行う。
 */
@Component
public class CurrentUserUtil {

    /**
     * 現在のリクエストの管理者ユーザーIDを取得する。
     *
     * @return 管理者ユーザーID（未認証の場合はnull）
     */
    public Long getCurrentAdminUserId() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        Object value = attributes.getRequest().getAttribute(AuthConstant.REQUEST_ATTR_ADMIN_USER_ID);
        return (value instanceof Long) ? (Long) value : null;
    }
}
