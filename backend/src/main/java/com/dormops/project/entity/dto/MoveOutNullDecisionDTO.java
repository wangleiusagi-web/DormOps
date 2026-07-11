package com.dormops.project.entity.dto;

import javax.validation.constraints.NotNull;

/**
 * Excel取込確定時のE002（退寮日が解釈不可）に対する在寮中扱いの個別判断DTO
 * （プレビューの{@code excelRowNumber}をキーとする）。
 */
public class MoveOutNullDecisionDTO {

    /**
     * プレビューの{@code excelRowNumber}。
     */
    @NotNull(message = "excelRowNumberは必須です")
    private Integer excelRowNumber;

    /**
     * trueの場合、退寮日をNULL（在寮中）として確定する。
     */
    @NotNull(message = "treatAsStillResidingは必須です")
    private Boolean treatAsStillResiding;

    public Integer getExcelRowNumber() {
        return excelRowNumber;
    }

    public void setExcelRowNumber(Integer excelRowNumber) {
        this.excelRowNumber = excelRowNumber;
    }

    public Boolean getTreatAsStillResiding() {
        return treatAsStillResiding;
    }

    public void setTreatAsStillResiding(Boolean treatAsStillResiding) {
        this.treatAsStillResiding = treatAsStillResiding;
    }
}
