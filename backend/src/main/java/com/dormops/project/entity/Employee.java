package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 社員（入居者）エンティティ（{@code employee}テーブルに対応）。
 */
public class Employee implements Serializable {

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
     * 社員ID（会社発行の社員番号、英数字コード形式、一意性チェックなし。{@code id}の内部主キーとは別項目）。
     */
    private String employeeNo;

    /**
     * 性別：1=男性, 2=女性。
     */
    private Integer gender;

    /**
     * 入居者区分：1=日本社員, 2=中国出張社員。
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
     * 初めて寮を使用した入寮日（日本社員のみ設定、設定後は不可変）。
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
     * 作成日時。
     */
    private LocalDateTime createdAt;

    /**
     * 更新日時。
     */
    private LocalDateTime updatedAt;

    /**
     * 論理削除フラグ：0=有効, 1=削除済。
     */
    private Integer isDeleted;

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
