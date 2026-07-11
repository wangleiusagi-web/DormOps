package com.dormops.project.entity.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * Excel取込確定リクエストDTO。
 * 画面上で入力された個別判断（寮種別設定・E002退寮日の在寮中扱い判断）をまとめて送信する
 * （05_Excel取込詳細仕様書.md 5.1節参照）。サーバー側はこれらを適用した上で再度フルバリデーションを実行する。
 * 入居者区分（旧E005）は2026-06-25、06_課題一覧.md No.0051でEnum拡張により必ず自動解決されるようになった
 * ため、個別選択の受け渡しは不要になった。
 */
public class ExcelImportConfirmDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 検出済み全ブロックの寮種別設定。
     */
    @NotEmpty(message = "寮種別を設定してください")
    @Valid
    private List<DormitoryTypeAssignmentDTO> dormitoryTypeAssignments;

    /**
     * E002（退寮日が解釈不可）の行に対する在寮中扱いの個別判断（任意）。
     */
    @Valid
    private List<MoveOutNullDecisionDTO> moveOutNullDecisions;

    public List<DormitoryTypeAssignmentDTO> getDormitoryTypeAssignments() {
        return dormitoryTypeAssignments;
    }

    public void setDormitoryTypeAssignments(List<DormitoryTypeAssignmentDTO> dormitoryTypeAssignments) {
        this.dormitoryTypeAssignments = dormitoryTypeAssignments;
    }

    public List<MoveOutNullDecisionDTO> getMoveOutNullDecisions() {
        return moveOutNullDecisions == null ? Collections.emptyList() : moveOutNullDecisions;
    }

    public void setMoveOutNullDecisions(List<MoveOutNullDecisionDTO> moveOutNullDecisions) {
        this.moveOutNullDecisions = moveOutNullDecisions;
    }
}
