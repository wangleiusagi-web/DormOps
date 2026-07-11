package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel取込のパース＋検証結果（内部処理専用モデル、APIレスポンスとしては使用しない）。
 * {@code ExcelImportParser}が1回のファイル走査でブロック・部屋データとエラーを同時に組み立てる際の
 * 受け渡し用コンテナ。
 */
public class ExcelImportParseResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<ExcelImportDormitoryBlockVO> blocks = new ArrayList<>();

    private List<ExcelImportErrorVO> errors = new ArrayList<>();

    public List<ExcelImportDormitoryBlockVO> getBlocks() {
        return blocks;
    }

    public void setBlocks(List<ExcelImportDormitoryBlockVO> blocks) {
        this.blocks = blocks;
    }

    public List<ExcelImportErrorVO> getErrors() {
        return errors;
    }

    public void setErrors(List<ExcelImportErrorVO> errors) {
        this.errors = errors;
    }
}
