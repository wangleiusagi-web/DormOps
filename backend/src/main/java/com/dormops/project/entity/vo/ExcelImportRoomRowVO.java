package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Excel取込における部屋データ行のパース結果（内部処理用モデル兼プレビューAPIのレスポンス行）。
 * 05_Excel取込詳細仕様書.md 1.1節の固定列マッピングに基づき、Excelの1データ行を1部屋として表現する。
 */
public class ExcelImportRoomRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Excel上の行番号（1始まり）。
     */
    private Integer excelRowNumber;

    /**
     * 部屋名称（部屋詳細列）。
     */
    private String roomName;

    /**
     * 日額基準料金（数値変換できた場合のみ。できない場合はnull＝E003）。
     */
    private BigDecimal dailyBaseRent;

    /**
     * エアコン設置有無（テキストに「有」が含まれる場合のみtrue）。
     */
    private Boolean hasAircon;

    /**
     * 空室行か（氏名が空欄）。
     */
    private Boolean isVacant;

    /**
     * 氏名（空室の場合null）。
     */
    private String employeeName;

    /**
     * 入居者区分：1=日本社員, 2=CDXT, 3=瀋陽, 4=大連, 5=その他（2026-06-25、06_課題一覧.md No.0051で
     * 2値から5値に拡張。所属列の値から必ずいずれかに解決されるため、vacantな行を除き常に非null）。
     */
    private Integer employeeType;

    /**
     * 所属列の元の値（入居者区分判定材料。DBには保存しない）。
     */
    private String affiliationText;

    /**
     * 事業部列の値（{@code employee.department}）。
     */
    private String department;

    /**
     * 電話番号。
     */
    private String phone;

    /**
     * メールアドレス。
     */
    private String email;

    /**
     * 赴任日。
     */
    private LocalDate arrivalDate;

    /**
     * 入寮日。
     */
    private LocalDate moveInDate;

    /**
     * 退寮日（解釈できた場合のみ）。
     */
    private LocalDate moveOutDate;

    /**
     * 退寮日が解釈不可（E002）の場合の元テキスト。
     */
    private String moveOutDateRaw;

    /**
     * 初めて寮を使用した入寮日。
     */
    private LocalDate firstDormitoryDate;

    public Integer getExcelRowNumber() {
        return excelRowNumber;
    }

    public void setExcelRowNumber(Integer excelRowNumber) {
        this.excelRowNumber = excelRowNumber;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public BigDecimal getDailyBaseRent() {
        return dailyBaseRent;
    }

    public void setDailyBaseRent(BigDecimal dailyBaseRent) {
        this.dailyBaseRent = dailyBaseRent;
    }

    public Boolean getHasAircon() {
        return hasAircon;
    }

    public void setHasAircon(Boolean hasAircon) {
        this.hasAircon = hasAircon;
    }

    public Boolean getIsVacant() {
        return isVacant;
    }

    public void setIsVacant(Boolean isVacant) {
        this.isVacant = isVacant;
    }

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

    public String getAffiliationText() {
        return affiliationText;
    }

    public void setAffiliationText(String affiliationText) {
        this.affiliationText = affiliationText;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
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

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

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

    public String getMoveOutDateRaw() {
        return moveOutDateRaw;
    }

    public void setMoveOutDateRaw(String moveOutDateRaw) {
        this.moveOutDateRaw = moveOutDateRaw;
    }

    public LocalDate getFirstDormitoryDate() {
        return firstDormitoryDate;
    }

    public void setFirstDormitoryDate(LocalDate firstDormitoryDate) {
        this.firstDormitoryDate = firstDormitoryDate;
    }
}
