package com.dormops.project.mapper;

import com.dormops.project.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 管理者ユーザー永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface AdminUserMapper {

    /**
     * ログインIDから有効な管理者ユーザーを1件取得する。
     */
    AdminUser selectByLoginId(@Param("loginId") String loginId);

    /**
     * 管理者ユーザーIDから有効な管理者ユーザーを1件取得する。
     */
    AdminUser selectById(@Param("id") Long id);

    /**
     * 有効な管理者ユーザーの件数を取得する（初期データ投入判定用）。
     */
    long countActive();

    /**
     * 管理者ユーザーを1件登録する。
     */
    int insert(AdminUser adminUser);
}
