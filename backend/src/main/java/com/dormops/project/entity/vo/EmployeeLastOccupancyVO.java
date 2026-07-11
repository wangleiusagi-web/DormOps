package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 入居者の直近の入退寮日（2026-06-23、06_課題一覧.md No.31で追加）。
 * {@code EmployeeMapper.selectLastOccupancyByEmployeeId}の結果マッピング専用に使用し、
 * {@code EmployeeVO}の{@code lastMoveInDate}／{@code lastMoveOutDate}を組み立てるために用いる。
 * 現在有効か否かを問わず、入寮日が最も新しい1件を対象とする
 * （{@code EmployeeCurrentOccupancyVO}は現在有効な入居履歴限定のため別物）。
 */
public class EmployeeLastOccupancyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate moveInDate;

    private LocalDate moveOutDate;

    public LocalDate getMoveInDate() {
        return moveInDate;
    }

    public void setMoveInDate(LocalDate moveInDate) {
        this.moveInDate = moveInDate;
    }

    public LocalDate getMoveOutDate() {
        return moveOutDate;
    }

    public void setMoveOutDate(LocalDate moveOutDate) {
        this.moveOutDate = moveOutDate;
    }
}
