package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.StorageLocationQueryDTO;
import com.dormops.project.entity.dto.StorageLocationSaveDTO;
import com.dormops.project.entity.vo.StorageLocationVO;

/**
 * 保管場所管理業務インターフェース。
 */
public interface StorageLocationService {

    /**
     * 保管場所一覧をページングして取得する。
     */
    PageResult<StorageLocationVO> getStorageLocationList(StorageLocationQueryDTO queryDTO);

    /**
     * 保管場所を新規登録する。
     *
     * @return 新規登録した保管場所ID
     */
    Long createStorageLocation(StorageLocationSaveDTO saveDTO);

    /**
     * 保管場所を更新する。
     */
    void updateStorageLocation(Long id, StorageLocationSaveDTO saveDTO);
}
