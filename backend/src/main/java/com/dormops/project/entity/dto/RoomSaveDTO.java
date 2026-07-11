package com.dormops.project.entity.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 部屋新規登録・更新リクエストDTO。
 */
public class RoomSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮ID。
     */
    @NotNull(message = "寮を選択してください")
    private Long dormitoryId;

    /**
     * 部屋名称。
     */
    @NotBlank(message = "部屋名称を入力してください")
    @Size(max = 100, message = "100文字以内で入力してください")
    private String roomName;

    /**
     * 部屋面積（㎡）。
     */
    @DecimalMin(value = "0.01", message = "正の数値で入力してください")
    private BigDecimal area;

    /**
     * 定員。
     */
    @NotNull(message = "定員を入力してください")
    @Min(value = 1, message = "定員を入力してください")
    private Integer capacity;

    /**
     * 日額基準料金（円）。寮費算定（案A）の基礎値のため必須（2026-06-24、06_課題一覧.md No.0044で
     * 「月額基準料金」から改名）。
     */
    @NotNull(message = "日額基準料金を入力してください")
    @DecimalMin(value = "0.00", message = "正の数値で入力してください")
    private BigDecimal dailyBaseRent;

    /**
     * エアコン設置有無：0=無, 1=有。
     */
    private Integer hasAircon;

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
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
}
