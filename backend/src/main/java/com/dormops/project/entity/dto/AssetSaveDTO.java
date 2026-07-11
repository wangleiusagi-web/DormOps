package com.dormops.project.entity.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 備品新規登録・更新リクエストDTO。
 * {@code status}は退去時備品処理（S16）の処理結果からのみ更新されるため、本DTOには含めない。
 * {@code storageLocationId}はS15（名称・種別編集）では未設定のまま送信し、S17（保管場所変更）でのみ
 * 設定する（同一エンドポイント{@code PUT /api/assets/{id}}を両画面で共用する）。
 */
public class AssetSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 備品名称。
     */
    @NotBlank(message = "備品名称を入力してください")
    @Size(max = 100, message = "100文字以内で入力してください")
    private String assetName;

    /**
     * 備品種別。
     */
    @Size(max = 100, message = "100文字以内で入力してください")
    private String assetType;

    /**
     * 保管場所ID（S17の保管場所変更でのみ使用。保管中（status=1）の備品のみ変更可能）。
     */
    private Long storageLocationId;

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getAssetType() {
        return assetType;
    }

    public void setAssetType(String assetType) {
        this.assetType = assetType;
    }

    public Long getStorageLocationId() {
        return storageLocationId;
    }

    public void setStorageLocationId(Long storageLocationId) {
        this.storageLocationId = storageLocationId;
    }
}
