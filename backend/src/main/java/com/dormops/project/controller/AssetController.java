package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.AssetQueryDTO;
import com.dormops.project.entity.dto.AssetSaveDTO;
import com.dormops.project.entity.vo.AssetVO;
import com.dormops.project.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 備品管理コントローラー。
 * 備品マスタの検索・登録・更新APIを提供する（論理削除は提供しない。廃棄は退去時備品処理経由で行う）。
 */
@RestController
@RequestMapping("/api/assets")
public class AssetController {

    @Autowired
    private AssetService assetService;

    /**
     * 備品一覧取得API（検索・ページング）。
     *
     * @param queryDTO 検索条件（page, size, status, storageLocationId）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<AssetVO>> getAssetList(AssetQueryDTO queryDTO) {
        PageResult<AssetVO> pageResult = assetService.getAssetList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }

    /**
     * 備品新規登録API。
     *
     * @param saveDTO 備品登録リクエストパラメータ
     * @return 新規登録した備品ID
     */
    @PostMapping
    public Result<Long> createAsset(@Valid @RequestBody AssetSaveDTO saveDTO) {
        Long id = assetService.createAsset(saveDTO);
        return Result.success(CommonMessageConstant.CREATE_SUCCESS, id);
    }

    /**
     * 備品更新API。名称・種別の編集（S15）、保管場所の変更（S17）の両方で使用する。
     *
     * @param id      備品ID（パスパラメータ）
     * @param saveDTO 備品更新リクエストパラメータ
     */
    @PutMapping("/{id}")
    public Result<Void> updateAsset(@PathVariable Long id, @Valid @RequestBody AssetSaveDTO saveDTO) {
        assetService.updateAsset(id, saveDTO);
        return Result.success(CommonMessageConstant.UPDATE_SUCCESS, null);
    }
}
