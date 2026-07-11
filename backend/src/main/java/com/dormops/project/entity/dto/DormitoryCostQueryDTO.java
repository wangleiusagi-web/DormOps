package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 寮コスト一覧検索リクエストDTO。
 */
public class DormitoryCostQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 寮ID（絞り込み条件）。S23一覧画面の検索条件からは削除されたが（2026-06-25、06_課題一覧.md No.0055。
     * 寮単位で見る意味が薄いため）、S24新規登録画面で選択した寮の直近の寮コストを取得する目的で
     * 本APIを再利用するために維持する（{@code page=1, size=1}と組み合わせて使用）。
     */
    private Long dormitoryId;

    /**
     * 対象年月の範囲開始（絞り込み条件、例：2026-04。2026-06-25、06_課題一覧.md No.0056で
     * 単一の`targetYearMonth`からFrom/Toの範囲指定に変更）。
     */
    private String fromYearMonth;

    /**
     * 対象年月の範囲終了（絞り込み条件、例：2026-06）。
     */
    private String toYearMonth;

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public String getFromYearMonth() {
        return fromYearMonth;
    }

    public void setFromYearMonth(String fromYearMonth) {
        this.fromYearMonth = fromYearMonth;
    }

    public String getToYearMonth() {
        return toYearMonth;
    }

    public void setToYearMonth(String toYearMonth) {
        this.toYearMonth = toYearMonth;
    }
}
