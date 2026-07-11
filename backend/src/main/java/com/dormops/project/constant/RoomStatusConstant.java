package com.dormops.project.constant;

/**
 * 部屋の現在状況の列挙定数クラス（2026-06-23、06_課題一覧.md No.27で追加。2026-06-24、No.0041で
 * OCCUPIEDを「満室未満」に再定義しFULLを新設、3値から4値に拡張）。
 * DBの物理列ではなく、現在有効な入居履歴の件数と{@code room.capacity}の比較から導出する表示専用の値である。
 * 定員は強制制約ではないため、定員を超える入寮も許可し、その場合はOVERCAPACITYとして表示する。
 */
public final class RoomStatusConstant {

    private RoomStatusConstant() {
    }

    /** 空室（有効な入居履歴が0件）。 */
    public static final String VACANT = "VACANT";

    /** 入居中（有効な入居履歴が1件以上、定員未満）。 */
    public static final String OCCUPIED = "OCCUPIED";

    /** 満室（有効な入居履歴の件数が定員と同数。2026-06-24、No.0041で新設）。 */
    public static final String FULL = "FULL";

    /** 超員（有効な入居履歴が定員を超えている）。 */
    public static final String OVERCAPACITY = "OVERCAPACITY";

    /**
     * 有効な入居履歴の件数と定員から状況を判定する。
     */
    public static String resolve(long activeCount, Integer capacity) {
        if (activeCount <= 0) {
            return VACANT;
        }
        if (capacity != null && activeCount > capacity) {
            return OVERCAPACITY;
        }
        if (capacity != null && activeCount == capacity) {
            return FULL;
        }
        return OCCUPIED;
    }
}
