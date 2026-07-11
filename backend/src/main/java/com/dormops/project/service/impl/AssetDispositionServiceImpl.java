package com.dormops.project.service.impl;

import com.dormops.project.constant.AssetDispositionMessageConstant;
import com.dormops.project.constant.AssetMessageConstant;
import com.dormops.project.constant.AssetStatusConstant;
import com.dormops.project.constant.DispositionTypeConstant;
import com.dormops.project.constant.OperationTypeConstant;
import com.dormops.project.entity.Asset;
import com.dormops.project.entity.AssetDispositionHistory;
import com.dormops.project.entity.OccupancyHistory;
import com.dormops.project.entity.dto.AssetDispositionItemDTO;
import com.dormops.project.entity.dto.AssetDispositionQueryDTO;
import com.dormops.project.entity.dto.AssetDispositionSaveDTO;
import com.dormops.project.entity.vo.AssetDispositionHistoryVO;
import com.dormops.project.entity.vo.AssetDispositionResultVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.AssetDispositionHistoryMapper;
import com.dormops.project.mapper.AssetMapper;
import com.dormops.project.mapper.OccupancyHistoryMapper;
import com.dormops.project.service.AssetDispositionService;
import com.dormops.project.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 退去時備品処理業務実装クラス。
 * 02_業務ロジック詳細設計書.md 5節の処理ロジックを実装する。
 */
@Service
public class AssetDispositionServiceImpl implements AssetDispositionService {

    @Autowired
    private AssetDispositionHistoryMapper assetDispositionHistoryMapper;

    @Autowired
    private AssetMapper assetMapper;

    @Autowired
    private OccupancyHistoryMapper occupancyHistoryMapper;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 退去時備品処理状況を取得する。
     */
    @Override
    public List<AssetDispositionHistoryVO> getAssetDispositionList(AssetDispositionQueryDTO queryDTO) {
        return assetDispositionHistoryMapper.selectByCondition(queryDTO);
    }

    /**
     * 退去対象の備品について処理を登録する。処理区分＝保管の場合は保管場所を必須とする。
     * 登録ごとに対応する備品の現在の状態（廃棄→2、保管→1、次回利用→0）・保管場所を更新し、
     * 操作ログを1件記録する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssetDispositionResultVO registerAssetDispositions(AssetDispositionSaveDTO saveDTO) {
        validateOccupancyExists(saveDTO.getOccupancyHistoryId());

        int registeredCount = 0;
        for (AssetDispositionItemDTO item : saveDTO.getItems()) {
            registerOneDisposition(saveDTO.getOccupancyHistoryId(), item);
            registeredCount++;
        }

        return new AssetDispositionResultVO(registeredCount);
    }

    /**
     * 1件分の備品処理を登録し、備品の状態を連動更新する。
     */
    private void registerOneDisposition(Long occupancyHistoryId, AssetDispositionItemDTO item) {
        Asset asset = findAssetOrThrow(item.getAssetId());
        validateStorageLocationRequired(item);

        AssetDispositionHistory history = new AssetDispositionHistory();
        history.setAssetId(item.getAssetId());
        history.setOccupancyHistoryId(occupancyHistoryId);
        history.setDispositionType(item.getDispositionType());
        history.setStorageLocationId(
                DispositionTypeConstant.STORAGE.equals(item.getDispositionType()) ? item.getStorageLocationId() : null);
        history.setDisposedAt(LocalDate.now());
        history.setRemark(item.getRemark());
        assetDispositionHistoryMapper.insert(history);

        Integer newStatus = resolveAssetStatus(item.getDispositionType());
        Long newStorageLocationId = DispositionTypeConstant.STORAGE.equals(item.getDispositionType())
                ? item.getStorageLocationId() : null;
        assetMapper.updateStatusAndStorageLocation(item.getAssetId(), newStatus, newStorageLocationId);

        recordDispositionLog(history, asset);
    }

    /**
     * 処理区分から更新後の備品状態を判定する（02-5：廃棄→2、保管→1、次回利用→0）。
     */
    private Integer resolveAssetStatus(Integer dispositionType) {
        if (DispositionTypeConstant.DISPOSAL.equals(dispositionType)) {
            return AssetStatusConstant.DISPOSED;
        }
        if (DispositionTypeConstant.STORAGE.equals(dispositionType)) {
            return AssetStatusConstant.IN_STORAGE;
        }
        return AssetStatusConstant.IN_USE;
    }

    private void validateStorageLocationRequired(AssetDispositionItemDTO item) {
        if (DispositionTypeConstant.STORAGE.equals(item.getDispositionType()) && item.getStorageLocationId() == null) {
            throw new BusinessException(AssetDispositionMessageConstant.STORAGE_LOCATION_REQUIRED);
        }
    }

    private void validateOccupancyExists(Long occupancyHistoryId) {
        OccupancyHistory occupancyHistory = occupancyHistoryMapper.selectById(occupancyHistoryId);
        if (occupancyHistory == null) {
            throw new BusinessException(AssetDispositionMessageConstant.OCCUPANCY_NOT_FOUND);
        }
    }

    private Asset findAssetOrThrow(Long id) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(AssetMessageConstant.ASSET_NOT_FOUND);
        }
        return asset;
    }

    private void recordDispositionLog(AssetDispositionHistory history, Asset asset) {
        String dispositionTypeName = resolveDispositionTypeName(history.getDispositionType());
        String content = String.format(AssetDispositionMessageConstant.OPERATION_CONTENT_FORMAT,
                dispositionTypeName, asset.getAssetName());
        operationLogService.record(OperationTypeConstant.ASSET_DISPOSITION, "asset_disposition_history",
                history.getId(), content);
    }

    private String resolveDispositionTypeName(Integer dispositionType) {
        if (DispositionTypeConstant.DISPOSAL.equals(dispositionType)) {
            return "廃棄";
        }
        if (DispositionTypeConstant.STORAGE.equals(dispositionType)) {
            return "保管";
        }
        return "次回利用";
    }
}
