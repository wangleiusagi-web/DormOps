package com.dormops.project.entity.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 寮新規登録・更新リクエストDTO。
 */
public class DormitorySaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮名称。
     */
    @NotBlank(message = "寮名称を入力してください")
    @Size(max = 100, message = "100文字以内で入力してください")
    private String dormitoryName;

    /**
     * 住所。
     */
    @NotBlank(message = "住所を入力してください")
    @Size(max = 255, message = "255文字以内で入力してください")
    private String address;

    /**
     * 間取り。
     */
    @Size(max = 50, message = "50文字以内で入力してください")
    private String layout;

    /**
     * 寮種別（1=男性寮, 2=女性寮）。
     */
    @NotNull(message = "寮種別を選択してください")
    private Integer dormitoryType;

    /**
     * 備考。
     */
    @Size(max = 500, message = "500文字以内で入力してください")
    private String remark;

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getLayout() {
        return layout;
    }

    public void setLayout(String layout) {
        this.layout = layout;
    }

    public Integer getDormitoryType() {
        return dormitoryType;
    }

    public void setDormitoryType(Integer dormitoryType) {
        this.dormitoryType = dormitoryType;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
