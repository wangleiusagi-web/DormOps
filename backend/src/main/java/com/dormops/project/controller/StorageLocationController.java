package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.StorageLocationQueryDTO;
import com.dormops.project.entity.dto.StorageLocationSaveDTO;
import com.dormops.project.entity.vo.StorageLocationVO;
import com.dormops.project.service.StorageLocationService;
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
 * 保管場所管理コントローラー。
 * 保管場所マスタの検索・登録・更新APIを提供する。
 */
@RestController
@RequestMapping("/api/storage-locations")
public class StorageLocationController {

    @Autowired
    private StorageLocationService storageLocationService;

    /**
     * 保管場所一覧取得API（検索・ページング）。
     *
     * @param queryDTO 検索条件（page, size, locationName）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<StorageLocationVO>> getStorageLocationList(StorageLocationQueryDTO queryDTO) {
        PageResult<StorageLocationVO> pageResult = storageLocationService.getStorageLocationList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }

    /**
     * 保管場所新規登録API。
     *
     * @param saveDTO 保管場所登録リクエストパラメータ
     * @return 新規登録した保管場所ID
     */
    @PostMapping
    public Result<Long> createStorageLocation(@Valid @RequestBody StorageLocationSaveDTO saveDTO) {
        Long id = storageLocationService.createStorageLocation(saveDTO);
        return Result.success(CommonMessageConstant.CREATE_SUCCESS, id);
    }

    /**
     * 保管場所更新API。
     *
     * @param id      保管場所ID（パスパラメータ）
     * @param saveDTO 保管場所更新リクエストパラメータ
     */
    @PutMapping("/{id}")
    public Result<Void> updateStorageLocation(@PathVariable Long id, @Valid @RequestBody StorageLocationSaveDTO saveDTO) {
        storageLocationService.updateStorageLocation(id, saveDTO);
        return Result.success(CommonMessageConstant.UPDATE_SUCCESS, null);
    }
}
