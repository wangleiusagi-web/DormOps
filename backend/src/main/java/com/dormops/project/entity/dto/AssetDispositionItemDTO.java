package com.dormops.project.entity.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 備品処理登録リクエストDTOの内訳1件（{@code items}配列の要素）。
 * {@code storageLocationId}が処理区分＝保管の場合に必須であることはService層で検証する
 * （バリデーションアノテーションのみでは他フィールドとの相関チェックができないため）。
 */
public class AssetDispositionItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 備品ID。
     */
    @NotNull(message = "備品を選択してください")
    private Long assetId;

    /**
     * 処理区分：0=廃棄, 1=保管, 2=次回利用。
     */
    @NotNull(message = "処理区分を選択してください")
    private Integer dispositionType;

    /**
     * 保管場所ID（処理区分＝保管の場合のみ必須）。
     */
    private Long storageLocationId;

    /**
     * 備考。
     */
    @Size(max = 255, message = "255文字以内で入力してください")
    private String remark;

    public Long getAssetId() {
        return assetId;
    }

    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }

    public Integer getDispositionType() {
        return dispositionType;
    }

    public void setDispositionType(Integer dispositionType) {
        this.dispositionType = dispositionType;
    }

    public Long getStorageLocationId() {
        return storageLocationId;
    }

    public void setStorageLocationId(Long storageLocationId) {
        this.storageLocationId = storageLocationId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
