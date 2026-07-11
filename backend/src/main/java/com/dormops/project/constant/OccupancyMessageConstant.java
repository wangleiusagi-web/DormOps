package com.dormops.project.constant;

/**
 * 入退寮管理モジュールのメッセージ文言定数クラス。
 */
public final class OccupancyMessageConstant {

    private OccupancyMessageConstant() {
    }

    public static final String OCCUPANCY_NOT_FOUND = "指定された入居履歴が見つかりません";

    public static final String EMPLOYEE_NOT_FOUND = "指定された入居者が見つかりません";

    public static final String ROOM_NOT_FOUND = "指定された部屋が見つかりません";

    public static final String DORMITORY_NOT_FOUND = "指定された寮が見つかりません";

    public static final String EMPLOYEE_OVERLAP = "この社員は同期間に他の部屋へ入居中です";

    public static final String GENDER_DORMITORY_TYPE_MISMATCH = "入居者の性別と寮種別が一致しません";

    public static final String MOVE_OUT_DATE_BEFORE_MOVE_IN = "退寮日は入寮日以降の日付にしてください";

    public static final String ALREADY_MOVED_OUT = "この入居履歴は既に退寮済みです";

    public static final String OPERATION_CONTENT_MOVE_IN = "入寮登録：%s → %s %s";

    public static final String OPERATION_CONTENT_MOVE_OUT = "退寮確定：%s、退寮日%s、理由：%s";

    public static final String MOVE_OUT_REASON_NONE = "未入力";
}
