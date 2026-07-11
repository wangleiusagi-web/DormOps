package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理者ユーザーエンティティ（{@code admin_user}テーブルに対応）。
 * 総務部門担当者のログイン専用アカウントであり、入居者データ（{@link Employee}）とは別人格である。
 */
public class AdminUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 管理者ユーザーID。
     */
    private Long id;

    /**
     * ログインID（例：admin001）。
     */
    private String loginId;

    /**
     * パスワードハッシュ（BCrypt）。
     */
    private String passwordHash;

    /**
     * 表示名（ログイン後に画面表示する氏名）。
     */
    private String displayName;

    /**
     * ステータス：0=無効化, 1=有効。
     */
    private Integer status;

    /**
     * 作成日時。
     */
    private LocalDateTime createdAt;

    /**
     * 更新日時。
     */
    private LocalDateTime updatedAt;

    /**
     * 論理削除フラグ：0=有効, 1=削除済。
     */
    private Integer isDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
