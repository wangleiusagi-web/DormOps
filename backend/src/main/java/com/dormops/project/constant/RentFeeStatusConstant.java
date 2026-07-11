package com.dormops.project.constant;

/**
 * 寮費確定ステータスの列挙定数クラス（{@code rent_fee.status}）。
 */
public final class RentFeeStatusConstant {

    private RentFeeStatusConstant() {
    }

    /** 未確定。 */
    public static final Integer UNCONFIRMED = 0;

    /** 確定。 */
    public static final Integer CONFIRMED = 1;
}
