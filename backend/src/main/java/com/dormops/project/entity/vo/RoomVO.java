package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 部屋情報レスポンスVO。
 */
public class RoomVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 部屋ID。
     */
    private Long id;

    /**
     * 寮ID。
     */
    private Long dormitoryId;

    /**
     * 寮名称（結合表示用）。
     */
    private String dormitoryName;

    /**
     * 部屋番号（寮単位の連番、1から開始。2026-06-23、06_課題一覧.md No.11で追加）。
     */
    private Integer roomNo;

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
     * 日額基準料金（円）。寮費算定（案A）の基礎値（2026-06-24、06_課題一覧.md No.0044で
     * 「月額基準料金」から改名）。
     */
    private BigDecimal dailyBaseRent;

    /**
     * エアコン設置有無：0=無, 1=有。
     */
    private Integer hasAircon;

    /**
     * 現在の状況（2026-06-23追加、No.27でvacant booleanから3値のstatusに変更。2026-06-24、No.0041で4値に拡張）。
     * {@code RoomStatusConstant}のVACANT／OCCUPIED／FULL／OVERCAPACITYのいずれか。
     * 有効な入居履歴の件数と{@code capacity}の比較から算出する（定員は強制制約ではないため、
     * 超過時も入寮自体は許可し、状況表示のみOVERCAPACITYとする）。
     */
    private String status;

    /**
     * 入居中人数（現在有効な入居履歴の件数。2026-06-24、No.0041で追加。statusと同じ値から算出）。
     */
    private Integer activeOccupantCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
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

    public BigDecimal getDailyBaseRent() {
        return dailyBaseRent;
    }

    public void setDailyBaseRent(BigDecimal dailyBaseRent) {
        this.dailyBaseRent = dailyBaseRent;
    }

    public Integer getHasAircon() {
        return hasAircon;
    }

    public void setHasAircon(Integer hasAircon) {
        this.hasAircon = hasAircon;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getActiveOccupantCount() {
        return activeOccupantCount;
    }

    public void setActiveOccupantCount(Integer activeOccupantCount) {
        this.activeOccupantCount = activeOccupantCount;
    }
}
