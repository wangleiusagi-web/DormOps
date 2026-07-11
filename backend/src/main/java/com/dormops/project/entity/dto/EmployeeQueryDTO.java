package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 入居者一覧検索リクエストDTO。
 */
public class EmployeeQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 氏名（部分一致）。
     */
    private String employeeName;

    /**
     * 入居者区分（1=日本社員, 2=中国出張社員）。
     */
    private Integer employeeType;

    /**
     * 性別（1=男性, 2=女性）。
     */
    private Integer gender;

    /**
     * 入居状況（0=在寮中, 1=未入居・退寮済）。省略時は全件（2026-06-23、06_課題一覧.md No.30で追加）。
     */
    private Integer occupancyStatus;

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Integer getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(Integer employeeType) {
        this.employeeType = employeeType;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getOccupancyStatus() {
        return occupancyStatus;
    }

    public void setOccupancyStatus(Integer occupancyStatus) {
        this.occupancyStatus = occupancyStatus;
    }
}
