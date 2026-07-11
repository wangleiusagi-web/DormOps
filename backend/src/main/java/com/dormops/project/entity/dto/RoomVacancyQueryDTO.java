package com.dormops.project.entity.dto;

import java.io.Serializable;

/**
 * 空き室一覧検索リクエストDTO。
 */
public class RoomVacancyQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮ID（絞り込み条件）。
     */
    private Long dormitoryId;

    /**
     * 男性向け（寮種別=1）の部屋を含めるか。デフォルトtrue（2026-06-25、06_課題一覧.md No.0054で
     * 単一選択（指定なし／男性／女性）からチェックボックス（表示対象と同様の複数選択）に変更）。
     */
    private Boolean includeMale = Boolean.TRUE;

    /**
     * 女性向け（寮種別=2）の部屋を含めるか。デフォルトtrue（2026-06-25、06_課題一覧.md No.0054で追加）。
     */
    private Boolean includeFemale = Boolean.TRUE;

    /**
     * エアコン設置済みの部屋を含めるか。デフォルトtrue（2026-06-25、06_課題一覧.md No.0054で追加）。
     */
    private Boolean includeAirconYes = Boolean.TRUE;

    /**
     * エアコン未設置の部屋を含めるか。デフォルトtrue（2026-06-25、06_課題一覧.md No.0054で追加）。
     */
    private Boolean includeAirconNo = Boolean.TRUE;

    /**
     * 空室（入居人数=0）を含めるか。デフォルトtrue（2026-06-24、06_課題一覧.md No.0040で追加。
     * No.0045でincludeFull（満員）の2値からS05と同じ4値に分割）。
     */
    private Boolean includeVacant = Boolean.TRUE;

    /**
     * 入居中（0＜入居人数＜定員）を含めるか。デフォルトtrue（2026-06-24、06_課題一覧.md No.0045で追加）。
     */
    private Boolean includeOccupied = Boolean.TRUE;

    /**
     * 満室（入居人数＝定員）を含めるか。デフォルトfalse（2026-06-24、06_課題一覧.md No.0040で追加。
     * No.0045で「満員」（OCCUPIED+OVERCAPACITY相当）から「満室」（FULLのみ）に意味を変更）。
     */
    private Boolean includeFull = Boolean.FALSE;

    /**
     * 超員（入居人数＞定員）を含めるか。デフォルトfalse（2026-06-24、06_課題一覧.md No.0045で追加）。
     */
    private Boolean includeOvercapacity = Boolean.FALSE;

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public Boolean getIncludeMale() {
        return includeMale;
    }

    public void setIncludeMale(Boolean includeMale) {
        this.includeMale = includeMale;
    }

    public Boolean getIncludeFemale() {
        return includeFemale;
    }

    public void setIncludeFemale(Boolean includeFemale) {
        this.includeFemale = includeFemale;
    }

    public Boolean getIncludeAirconYes() {
        return includeAirconYes;
    }

    public void setIncludeAirconYes(Boolean includeAirconYes) {
        this.includeAirconYes = includeAirconYes;
    }

    public Boolean getIncludeAirconNo() {
        return includeAirconNo;
    }

    public void setIncludeAirconNo(Boolean includeAirconNo) {
        this.includeAirconNo = includeAirconNo;
    }

    public Boolean getIncludeVacant() {
        return includeVacant;
    }

    public void setIncludeVacant(Boolean includeVacant) {
        this.includeVacant = includeVacant;
    }

    public Boolean getIncludeOccupied() {
        return includeOccupied;
    }

    public void setIncludeOccupied(Boolean includeOccupied) {
        this.includeOccupied = includeOccupied;
    }

    public Boolean getIncludeFull() {
        return includeFull;
    }

    public void setIncludeFull(Boolean includeFull) {
        this.includeFull = includeFull;
    }

    public Boolean getIncludeOvercapacity() {
        return includeOvercapacity;
    }

    public void setIncludeOvercapacity(Boolean includeOvercapacity) {
        this.includeOvercapacity = includeOvercapacity;
    }
}
