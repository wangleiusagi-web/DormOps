package com.dormops.project.entity.dto;

import javax.validation.constraints.NotNull;

/**
 * Excel取込確定時の寮種別個別設定DTO（プレビューの{@code blockIndex}をキーとする）。
 */
public class DormitoryTypeAssignmentDTO {

    /**
     * プレビューの{@code blockIndex}。
     */
    @NotNull(message = "blockIndexは必須です")
    private Integer blockIndex;

    /**
     * 寮種別：1=男性寮, 2=女性寮。
     */
    @NotNull(message = "dormitoryTypeは必須です")
    private Integer dormitoryType;

    public Integer getBlockIndex() {
        return blockIndex;
    }

    public void setBlockIndex(Integer blockIndex) {
        this.blockIndex = blockIndex;
    }

    public Integer getDormitoryType() {
        return dormitoryType;
    }

    public void setDormitoryType(Integer dormitoryType) {
        this.dormitoryType = dormitoryType;
    }
}
