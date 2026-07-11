package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.ExcelImportConfirmDTO;
import com.dormops.project.entity.vo.ExcelImportConfirmResultVO;
import com.dormops.project.entity.vo.ExcelImportDormitoryBlockVO;
import com.dormops.project.entity.vo.ExcelImportErrorVO;
import com.dormops.project.entity.vo.ExcelImportUploadResultVO;
import com.dormops.project.entity.vo.ExcelImportValidateResultVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * Excel取込業務インターフェース。
 * 05_Excel取込詳細仕様書.md・03_API仕様書.md「Excel取込（アップロード〜確定）」に対応する。
 */
public interface ExcelImportService {

    /**
     * Excelファイルをアップロードし、取込バッチを作成する。
     */
    ExcelImportUploadResultVO upload(MultipartFile file);

    /**
     * 保存済みファイルを再パースし、検証を実行する。検出した全エラーを{@code import_error}へ保存し直す。
     */
    ExcelImportValidateResultVO validate(Long batchId);

    /**
     * バッチに紐づく取込エラー一覧を取得する。
     */
    PageResult<ExcelImportErrorVO> getErrors(Long batchId);

    /**
     * 検証済みデータを寮ブロック単位でプレビューする（保存済みファイルを再パースする）。
     */
    PageResult<ExcelImportDormitoryBlockVO> getPreview(Long batchId);

    /**
     * 画面上の個別判断を適用した上で再度フルバリデーションを実行し、確定登録する。
     */
    ExcelImportConfirmResultVO confirm(Long batchId, ExcelImportConfirmDTO confirmDTO);
}
