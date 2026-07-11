package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * 備品処理登録結果VO。
 */
public class AssetDispositionResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 登録した件数。
     */
    private Integer registeredCount;

    public AssetDispositionResultVO() {
    }

    public AssetDispositionResultVO(Integer registeredCount) {
        this.registeredCount = registeredCount;
    }

    public Integer getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(Integer registeredCount) {
        this.registeredCount = registeredCount;
    }
}
