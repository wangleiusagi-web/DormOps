package com.dormops.project.entity.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 入居者新規登録・更新リクエストDTO。
 */
public class EmployeeSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 氏名。
     */
    @NotBlank(message = "氏名を入力してください")
    @Size(max = 100, message = "100文字以内で入力してください")
    private String employeeName;

    /**
     * 社員ID（会社発行の社員番号、英数字コード形式、任意項目、一意性チェックなし）。
     */
    @Size(max = 50, message = "50文字以内で入力してください")
    private String employeeNo;

    /**
     * 性別（1=男性, 2=女性）。
     */
    @NotNull(message = "性別を選択してください")
    private Integer gender;

    /**
     * 入居者区分（1=日本社員, 2=中国出張社員）。
     */
    @NotNull(message = "入居者区分を選択してください")
    private Integer employeeType;

    /**
     * 所属・事業部。
     */
    @Size(max = 100, message = "100文字以内で入力してください")
    private String department;

    /**
     * 赴任日。
     */
    private LocalDate arrivalDate;

    /**
     * 連絡先（電話）。半角数字・ハイフンのみ許可。
     */
    @Size(max = 50, message = "50文字以内で入力してください")
    @Pattern(regexp = "^[0-9-]*$", message = "電話番号の形式が正しくありません")
    private String phone;

    /**
     * 連絡先（メール）。
     */
    @Size(max = 100, message = "100文字以内で入力してください")
    @Email(message = "メールアドレスの形式が正しくありません")
    private String email;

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
}
