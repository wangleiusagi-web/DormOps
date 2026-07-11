package com.dormops.project.service;

import com.dormops.project.entity.dto.AssetDispositionQueryDTO;
import com.dormops.project.entity.dto.AssetDispositionSaveDTO;
import com.dormops.project.entity.vo.AssetDispositionHistoryVO;
import com.dormops.project.entity.vo.AssetDispositionResultVO;

import java.util.List;

/**
 * 退去時備品処理業務インターフェース。
 */
public interface AssetDispositionService {

    /**
     * 退去時備品処理状況を取得する（occupancyHistoryId条件）。
     */
    List<AssetDispositionHistoryVO> getAssetDispositionList(AssetDispositionQueryDTO queryDTO);

    /**
     * 退去対象の備品について、廃棄／保管／次回利用の処理を登録する（02-5）。
     * 登録と同時に対応する備品の現在の状態・保管場所を更新する。
     */
    AssetDispositionResultVO registerAssetDispositions(AssetDispositionSaveDTO saveDTO);
}
