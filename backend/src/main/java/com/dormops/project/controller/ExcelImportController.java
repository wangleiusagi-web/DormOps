package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.constant.ExcelImportMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.ExcelImportConfirmDTO;
import com.dormops.project.entity.vo.ExcelImportConfirmResultVO;
import com.dormops.project.entity.vo.ExcelImportDormitoryBlockVO;
import com.dormops.project.entity.vo.ExcelImportErrorVO;
import com.dormops.project.entity.vo.ExcelImportUploadResultVO;
import com.dormops.project.entity.vo.ExcelImportValidateResultVO;
import com.dormops.project.service.ExcelImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

/**
 * Excel取込コントローラー。
 * 既存運用Excel（寮単位のブロックが繰り返される非正規形式）のアップロード〜確定取込APIを提供する。
 * 05_Excel取込詳細仕様書.md・03_API仕様書.md「Excel取込（アップロード〜確定）」に対応する。
 */
@RestController
@RequestMapping("/api/excel-imports")
public class ExcelImportController {

    @Autowired
    private ExcelImportService excelImportService;

    /**
     * アップロードAPI。
     */
    @PostMapping("/upload")
    public Result<ExcelImportUploadResultVO> upload(@RequestParam("file") MultipartFile file) {
        ExcelImportUploadResultVO result = excelImportService.upload(file);
        return Result.success(ExcelImportMessageConstant.UPLOAD_SUCCESS, result);
    }

    /**
     * 検証実行API（列対応は05で確定済みの固定マッピングを適用するため、リクエストボディは不要）。
     */
    @PostMapping("/{batchId}/mapping")
    public Result<ExcelImportValidateResultVO> validate(@PathVariable Long batchId) {
        ExcelImportValidateResultVO result = excelImportService.validate(batchId);
        return Result.success(ExcelImportMessageConstant.VALIDATE_SUCCESS, result);
    }

    /**
     * エラー一覧取得API。
     */
    @GetMapping("/{batchId}/errors")
    public Result<PageResult<ExcelImportErrorVO>> getErrors(@PathVariable Long batchId) {
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, excelImportService.getErrors(batchId));
    }

    /**
     * プレビュー取得API。
     */
    @GetMapping("/{batchId}/preview")
    public Result<PageResult<ExcelImportDormitoryBlockVO>> getPreview(@PathVariable Long batchId) {
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, excelImportService.getPreview(batchId));
    }

    /**
     * 確定取込API。
     */
    @PostMapping("/{batchId}/confirm")
    public Result<ExcelImportConfirmResultVO> confirm(@PathVariable Long batchId,
                                                        @Valid @RequestBody ExcelImportConfirmDTO confirmDTO) {
        ExcelImportConfirmResultVO result = excelImportService.confirm(batchId, confirmDTO);
        return Result.success(ExcelImportMessageConstant.CONFIRM_SUCCESS, result);
    }
}
