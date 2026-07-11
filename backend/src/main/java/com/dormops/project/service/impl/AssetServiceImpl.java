package com.dormops.project.service.impl;

import com.dormops.project.constant.AssetMessageConstant;
import com.dormops.project.constant.AssetStatusConstant;
import com.dormops.project.entity.Asset;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.AssetQueryDTO;
import com.dormops.project.entity.dto.AssetSaveDTO;
import com.dormops.project.entity.vo.AssetVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.AssetMapper;
import com.dormops.project.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 備品管理業務実装クラス。
 */
@Service
public class AssetServiceImpl implements AssetService {

    @Autowired
    private AssetMapper assetMapper;

    /**
     * 備品一覧をページングして取得する。
     */
    @Override
    public PageResult<AssetVO> getAssetList(AssetQueryDTO queryDTO) {
        long total = assetMapper.countByCondition(queryDTO);
        List<AssetVO> list = assetMapper.selectByCondition(queryDTO);
        return new PageResult<>(total, list);
    }

    /**
     * 備品を新規登録する。新規登録時は常に「使用中」（status=0）、保管場所未設定とする。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAsset(AssetSaveDTO saveDTO) {
        Asset asset = new Asset();
        asset.setAssetName(saveDTO.getAssetName());
        asset.setAssetType(saveDTO.getAssetType());
        asset.setStatus(AssetStatusConstant.IN_USE);
        assetMapper.insert(asset);
        return asset.getId();
    }

    /**
     * 備品を更新する。名称・種別は常に更新する。保管場所IDが指定された場合は、
     * 保管中（status=1）の備品に限り保管場所のみ追加で更新する（S17の保管場所変更）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAsset(Long id, AssetSaveDTO saveDTO) {
        Asset existing = findAssetOrThrow(id);

        Asset asset = new Asset();
        asset.setId(id);
        asset.setAssetName(saveDTO.getAssetName());
        asset.setAssetType(saveDTO.getAssetType());
        assetMapper.update(asset);

        if (saveDTO.getStorageLocationId() != null) {
            if (!AssetStatusConstant.IN_STORAGE.equals(existing.getStatus())) {
                throw new BusinessException(AssetMessageConstant.NOT_IN_STORAGE);
            }
            assetMapper.updateStorageLocation(id, saveDTO.getStorageLocationId());
        }
    }

    /**
     * 備品IDから有効な備品を取得する。存在しない場合は業務例外をスローする。
     */
    private Asset findAssetOrThrow(Long id) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(AssetMessageConstant.ASSET_NOT_FOUND);
        }
        return asset;
    }
}
