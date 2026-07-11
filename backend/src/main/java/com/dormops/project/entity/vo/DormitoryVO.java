package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * 寮情報レスポンスVO。
 */
public class DormitoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮ID。
     */
    private Long id;

    /**
     * 寮名称。
     */
    private String dormitoryName;

    /**
     * 住所。
     */
    private String address;

    /**
     * 間取り。
     */
    private String layout;

    /**
     * 寮種別（1=男性寮, 2=女性寮）。
     */
    private Integer dormitoryType;

    /**
     * 備考。
     */
    private String remark;

    /**
     * 寮種別変更可否（2026-06-23追加）。
     * 当該寮の各部屋に紐づく有効な入居履歴が1件も存在しない場合はtrue、
     * 1件以上存在する場合はfalse（02-2.4の業務制約をそのまま反映した算出フィールド）。
     */
    private Boolean dormitoryTypeChangeable;

    /**
     * 部屋数（2026-06-24、06_課題一覧.md No.0042で追加）。
     */
    private Integer roomCount;

    /**
     * 総定員（各部屋のcapacityの合計。No.0042で追加）。
     */
    private Integer totalCapacity;

    /**
     * 入居人数（現在有効な入居履歴の件数。No.0042で追加）。
     */
    private Integer occupantCount;

    /**
     * 入居率（occupantCount/totalCapacity×100、%。totalCapacity=0の場合は0。No.0042で追加。
     * 定員は強制制約ではないため、超員の寮では100を超える値になり得る）。
     */
    private Integer occupancyRate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Boolean getDormitoryTypeChangeable() {
        return dormitoryTypeChangeable;
    }

    public void setDormitoryTypeChangeable(Boolean dormitoryTypeChangeable) {
        this.dormitoryTypeChangeable = dormitoryTypeChangeable;
    }

    public Integer getRoomCount() {
        return roomCount;
    }

    public void setRoomCount(Integer roomCount) {
        this.roomCount = roomCount;
    }

    public Integer getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(Integer totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public Integer getOccupantCount() {
        return occupantCount;
    }

    public void setOccupantCount(Integer occupantCount) {
        this.occupantCount = occupantCount;
    }

    public Integer getOccupancyRate() {
        return occupancyRate;
    }

    public void setOccupancyRate(Integer occupancyRate) {
        this.occupancyRate = occupancyRate;
    }
}
