package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.AssetQueryDTO;
import com.dormops.project.entity.dto.AssetSaveDTO;
import com.dormops.project.entity.vo.AssetVO;

/**
 * 備品管理業務インターフェース。
 */
public interface AssetService {

    /**
     * 備品一覧をページングして取得する。
     */
    PageResult<AssetVO> getAssetList(AssetQueryDTO queryDTO);

    /**
     * 備品を新規登録する。新規登録時の状態は常に「使用中」とする。
     *
     * @return 新規登録した備品ID
     */
    Long createAsset(AssetSaveDTO saveDTO);

    /**
     * 備品を更新する。名称・種別は常に更新し、保管場所IDが指定された場合は
     * 保管中（status=1）の備品に限り保管場所のみ追加で更新する（S17の保管場所変更）。
     */
    void updateAsset(Long id, AssetSaveDTO saveDTO);
}
