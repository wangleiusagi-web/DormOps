package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * 入居者の現在の入居状況（寮名称・部屋名称）レスポンスVO（2026-06-23追加）。
 * {@code EmployeeMapper.selectCurrentOccupancyByEmployeeId}の結果マッピング専用に使用し、
 * {@code EmployeeVO}の{@code currentDormitoryName}／{@code currentRoomName}を組み立てるために用いる。
 */
public class EmployeeCurrentOccupancyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入居履歴ID（2026-06-23追加。06_課題一覧.md No.32。S11退寮処理画面への遷移に使用）。
     */
    private Long id;

    /**
     * 現在の寮名称。
     */
    private String dormitoryName;

    /**
     * 現在の部屋名称。
     */
    private String roomName;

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

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
}
