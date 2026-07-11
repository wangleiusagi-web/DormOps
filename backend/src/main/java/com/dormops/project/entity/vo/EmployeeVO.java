package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 入居者情報レスポンスVO。
 */
public class EmployeeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 社員ID。
     */
    private Long id;

    /**
     * 氏名。
     */
    private String employeeName;

    /**
     * 社員ID（会社発行の社員番号、英数字コード形式。{@code id}の内部主キーとは別項目）。
     */
    private String employeeNo;

    /**
     * 性別（1=男性, 2=女性）。
     */
    private Integer gender;

    /**
     * 入居者区分（1=日本社員, 2=中国出張社員）。
     */
    private Integer employeeType;

    /**
     * 所属・事業部。
     */
    private String department;

    /**
     * 赴任日。
     */
    private LocalDate arrivalDate;

    /**
     * 初めて寮を使用した入寮日（中国出張社員の場合は常にnull）。
     */
    private LocalDate firstDormitoryDate;

    /**
     * 連絡先（電話）。
     */
    private String phone;

    /**
     * 連絡先（メール）。
     */
    private String email;

    /**
     * 現在有効な入居履歴ID（2026-06-23追加。06_課題一覧.md No.32）。
     * 現在有効な入居履歴が存在する場合のみ設定し、存在しない場合はnull。S11退寮処理画面への遷移に使用する。
     */
    private Long currentOccupancyId;

    /**
     * 現在の寮名称（2026-06-23追加）。
     * 現在有効な入居履歴（退寮日未設定）が存在する場合のみ設定し、存在しない場合はnull。
     */
    private String currentDormitoryName;

    /**
     * 現在の部屋名称（2026-06-23追加）。
     * 現在有効な入居履歴（退寮日未設定）が存在する場合のみ設定し、存在しない場合はnull。
     */
    private String currentRoomName;

    /**
     * 直近の入寮日（2026-06-23追加。06_課題一覧.md No.31）。
     * 入居履歴のうち入寮日が最も新しい1件（現在有効か否かを問わない）。履歴が無い場合はnull。
     */
    private LocalDate lastMoveInDate;

    /**
     * 直近の退寮日（2026-06-23追加。06_課題一覧.md No.31）。
     * 上記と同一レコードの退寮日。在寮中（未退寮）の場合はnull。
     */
    private LocalDate lastMoveOutDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmployeeNo() {
        return employeeNo;
    }

    public void setEmployeeNo(String employeeNo) {
        this.employeeNo = employeeNo;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(Integer employeeType) {
        this.employeeType = employeeType;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public LocalDate getFirstDormitoryDate() {
        return firstDormitoryDate;
    }

    public void setFirstDormitoryDate(LocalDate firstDormitoryDate) {
        this.firstDormitoryDate = firstDormitoryDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getCurrentOccupancyId() {
        return currentOccupancyId;
    }

    public void setCurrentOccupancyId(Long currentOccupancyId) {
        this.currentOccupancyId = currentOccupancyId;
    }

    public String getCurrentDormitoryName() {
        return currentDormitoryName;
    }

    public void setCurrentDormitoryName(String currentDormitoryName) {
        this.currentDormitoryName = currentDormitoryName;
    }

    public String getCurrentRoomName() {
        return currentRoomName;
    }

    public void setCurrentRoomName(String currentRoomName) {
        this.currentRoomName = currentRoomName;
    }

    public LocalDate getLastMoveInDate() {
        return lastMoveInDate;
    }

    public void setLastMoveInDate(LocalDate lastMoveInDate) {
        this.lastMoveInDate = lastMoveInDate;
    }

    public LocalDate getLastMoveOutDate() {
        return lastMoveOutDate;
    }

    public void setLastMoveOutDate(LocalDate lastMoveOutDate) {
        this.lastMoveOutDate = lastMoveOutDate;
    }
}
