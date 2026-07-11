package com.dormops.project.entity.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 保管場所新規登録・更新リクエストDTO。
 */
public class StorageLocationSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 名称。
     */
    @NotBlank(message = "名称を入力してください")
    @Size(max = 100, message = "100文字以内で入力してください")
    private String locationName;

    /**
     * 備考。
     */
    @Size(max = 255, message = "255文字以内で入力してください")
    private String remark;

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
