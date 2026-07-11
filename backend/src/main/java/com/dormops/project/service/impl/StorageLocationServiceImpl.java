package com.dormops.project.service.impl;

import com.dormops.project.constant.StorageLocationMessageConstant;
import com.dormops.project.entity.StorageLocation;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.StorageLocationQueryDTO;
import com.dormops.project.entity.dto.StorageLocationSaveDTO;
import com.dormops.project.entity.vo.StorageLocationVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.StorageLocationMapper;
import com.dormops.project.service.StorageLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 保管場所管理業務実装クラス。
 */
@Service
public class StorageLocationServiceImpl implements StorageLocationService {

    @Autowired
    private StorageLocationMapper storageLocationMapper;

    /**
     * 保管場所一覧をページングして取得する。
     */
    @Override
    public PageResult<StorageLocationVO> getStorageLocationList(StorageLocationQueryDTO queryDTO) {
        long total = storageLocationMapper.countByCondition(queryDTO);
        List<StorageLocation> storageLocations = storageLocationMapper.selectByCondition(queryDTO);
        List<StorageLocationVO> voList = new ArrayList<>(storageLocations.size());
        for (StorageLocation storageLocation : storageLocations) {
            voList.add(convertToVO(storageLocation));
        }
        return new PageResult<>(total, voList);
    }

    /**
     * 保管場所を新規登録する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createStorageLocation(StorageLocationSaveDTO saveDTO) {
        StorageLocation storageLocation = new StorageLocation();
        copyToEntity(saveDTO, storageLocation);
        storageLocationMapper.insert(storageLocation);
        return storageLocation.getId();
    }

    /**
     * 保管場所を更新する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStorageLocation(Long id, StorageLocationSaveDTO saveDTO) {
        findStorageLocationOrThrow(id);

        StorageLocation storageLocation = new StorageLocation();
        storageLocation.setId(id);
        copyToEntity(saveDTO, storageLocation);
        storageLocationMapper.update(storageLocation);
    }

    private StorageLocation findStorageLocationOrThrow(Long id) {
        StorageLocation storageLocation = storageLocationMapper.selectById(id);
        if (storageLocation == null) {
            throw new BusinessException(StorageLocationMessageConstant.STORAGE_LOCATION_NOT_FOUND);
        }
        return storageLocation;
    }

    private void copyToEntity(StorageLocationSaveDTO saveDTO, StorageLocation storageLocation) {
        storageLocation.setLocationName(saveDTO.getLocationName());
        storageLocation.setRemark(saveDTO.getRemark());
    }

    private StorageLocationVO convertToVO(StorageLocation storageLocation) {
        StorageLocationVO vo = new StorageLocationVO();
        vo.setId(storageLocation.getId());
        vo.setLocationName(storageLocation.getLocationName());
        vo.setRemark(storageLocation.getRemark());
        return vo;
    }
}
