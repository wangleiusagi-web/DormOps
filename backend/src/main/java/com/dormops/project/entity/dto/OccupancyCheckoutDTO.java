package com.dormops.project.entity.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 退寮確定リクエストDTO。
 */
public class OccupancyCheckoutDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 退寮日。
     */
    @NotNull(message = "退寮日を入力してください")
    private LocalDate moveOutDate;

    /**
     * 退寮理由。
     */
    @Size(max = 255, message = "255文字以内で入力してください")
    private String moveOutReason;

    public LocalDate getMoveOutDate() {
        return moveOutDate;
    }

    public void setMoveOutDate(LocalDate moveOutDate) {
        this.moveOutDate = moveOutDate;
    }

    public String getMoveOutReason() {
        return moveOutReason;
    }

    public void setMoveOutReason(String moveOutReason) {
        this.moveOutReason = moveOutReason;
    }
}
