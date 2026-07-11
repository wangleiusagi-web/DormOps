package com.dormops.project.entity.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 入寮登録リクエストDTO。
 */
public class OccupancyHistorySaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 社員ID。
     */
    @NotNull(message = "入居者を選択してください")
    private Long employeeId;

    /**
     * 部屋ID。
     */
    @NotNull(message = "部屋を選択してください")
    private Long roomId;

    /**
     * 入寮日。
     */
    @NotNull(message = "入寮日を入力してください")
    private LocalDate moveInDate;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public LocalDate getMoveInDate() {
        return moveInDate;
    }

    public void setMoveInDate(LocalDate moveInDate) {
        this.moveInDate = moveInDate;
    }
}
