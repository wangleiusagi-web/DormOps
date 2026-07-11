package com.dormops.project.entity.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 備品処理登録リクエストDTO。
 */
public class AssetDispositionSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 対象の入居履歴ID。
     */
    @NotNull(message = "対象の入居履歴を指定してください")
    private Long occupancyHistoryId;

    /**
     * 備品処理内容の配列。
     */
    @NotEmpty(message = "処理対象の備品を追加してください")
    @Valid
    private List<AssetDispositionItemDTO> items;

    public Long getOccupancyHistoryId() {
        return occupancyHistoryId;
    }

    public void setOccupancyHistoryId(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
    }

    public List<AssetDispositionItemDTO> getItems() {
        return items;
    }

    public void setItems(List<AssetDispositionItemDTO> items) {
        this.items = items;
    }
}
