package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.AssetDispositionQueryDTO;
import com.dormops.project.entity.dto.AssetDispositionSaveDTO;
import com.dormops.project.entity.vo.AssetDispositionHistoryVO;
import com.dormops.project.entity.vo.AssetDispositionResultVO;
import com.dormops.project.service.AssetDispositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 退去時備品処理コントローラー。
 */
@RestController
@RequestMapping("/api/asset-dispositions")
public class AssetDispositionController {

    @Autowired
    private AssetDispositionService assetDispositionService;

    /**
     * 退去時備品処理状況取得API。
     *
     * @param queryDTO 検索条件（occupancyHistoryId）
     * @return 備品処理履歴一覧
     */
    @GetMapping
    public Result<List<AssetDispositionHistoryVO>> getAssetDispositionList(AssetDispositionQueryDTO queryDTO) {
        List<AssetDispositionHistoryVO> list = assetDispositionService.getAssetDispositionList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, list);
    }

    /**
     * 備品処理登録API。
     *
     * @param saveDTO 備品処理登録リクエストパラメータ（occupancyHistoryId, items）
     * @return 登録結果（登録件数）
     */
    @PostMapping
    public Result<AssetDispositionResultVO> registerAssetDispositions(@Valid @RequestBody AssetDispositionSaveDTO saveDTO) {
        AssetDispositionResultVO result = assetDispositionService.registerAssetDispositions(saveDTO);
        return Result.success("備品処理を登録しました", result);
    }
}
