package com.dormops.project.constant;

/**
 * 入居履歴の在寮状況の列挙定数クラス（2026-06-23追加、03の検索条件{@code status}に対応）。
 * DBの物理列ではなく、{@code move_out_date}の有無から導出する検索条件専用の値である。
 */
public final class OccupancyStatusConstant {

    private OccupancyStatusConstant() {
    }

    /**
     * 在寮中（退寮日未設定）。
     */
    public static final Integer RESIDING = 0;

    /**
     * 退寮済（退寮日設定済）。
     */
    public static final Integer MOVED_OUT = 1;
}
