package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 空き室一覧レスポンスVO。
 */
public class RoomVacancyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 部屋ID。
     */
    private Long roomId;

    /**
     * 寮ID（2026-06-23追加。S13空き室一覧からS09入寮登録へ遷移する際、
     * 寮名称での再検索ではなくIDで直接寮を事前選択するために必要。06_課題一覧.md No.8で対応）。
     */
    private Long dormitoryId;

    /**
     * 寮名称。
     */
    private String dormitoryName;

    /**
     * 部屋名称。
     */
    private String roomName;

    /**
     * 部屋面積（㎡）。
     */
    private BigDecimal area;

    /**
     * 定員。
     */
    private Integer capacity;

    /**
     * 寮種別（1=男性寮, 2=女性寮）。
     */
    private Integer dormitoryType;

    /**
     * エアコン設置有無：0=無, 1=有（2026-06-25、06_課題一覧.md No.0053で追加）。
     */
    private Integer hasAircon;

    /**
     * 入居人数（現在有効な入居履歴の件数。2026-06-24、06_課題一覧.md No.0046で追加）。
     */
    private Integer activeOccupantCount;

    /**
     * 状況（VACANT=空室, OCCUPIED=入居中, FULL=満室, OVERCAPACITY=超員。
     * 2026-06-24、06_課題一覧.md No.0040で固定値'VACANT'から実際の4値算出に変更）。
     */
    private String status;

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public BigDecimal getArea() {
        return area;
    }

    public void setArea(BigDecimal area) {
        this.area = area;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getDormitoryType() {
        return dormitoryType;
    }

    public void setDormitoryType(Integer dormitoryType) {
        this.dormitoryType = dormitoryType;
    }

    public Integer getHasAircon() {
        return hasAircon;
    }

    public void setHasAircon(Integer hasAircon) {
        this.hasAircon = hasAircon;
    }

    public Integer getActiveOccupantCount() {
        return activeOccupantCount;
    }

    public void setActiveOccupantCount(Integer activeOccupantCount) {
        this.activeOccupantCount = activeOccupantCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
