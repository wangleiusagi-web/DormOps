package com.dormops.project.constant;

/**
 * 入居者管理モジュールのメッセージ文言定数クラス。
 */
public final class EmployeeMessageConstant {

    private EmployeeMessageConstant() {
    }

    public static final String EMPLOYEE_NOT_FOUND = "指定された入居者が見つかりません";

    /**
     * 在寮中（現在有効な入居履歴を持つ）入居者の削除を拒否する際のメッセージ
     * （2026-06-23、06_課題一覧.md No.26）。
     */
    public static final String EMPLOYEE_HAS_ACTIVE_OCCUPANCY = "在寮中の入居者は削除できません。先に退寮処理を行ってください";
}
