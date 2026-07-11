package com.dormops.project.mapper;

import com.dormops.project.entity.Asset;
import com.dormops.project.entity.dto.AssetQueryDTO;
import com.dormops.project.entity.vo.AssetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 備品永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface AssetMapper {

    /**
     * 検索条件に合致する備品の総件数を取得する。
     */
    long countByCondition(@Param("query") AssetQueryDTO query);

    /**
     * 検索条件に合致する備品一覧をページングして取得する（保管場所名称・保管開始日を結合・算出）。
     */
    List<AssetVO> selectByCondition(@Param("query") AssetQueryDTO query);

    /**
     * 備品IDから1件取得する（論理削除済みは除外）。
     */
    Asset selectById(@Param("id") Long id);

    /**
     * 備品を1件登録する。
     */
    int insert(Asset asset);

    /**
     * 備品名称・備品種別を更新する（S15）。
     */
    int update(Asset asset);

    /**
     * 備品の保管場所のみを更新する（S17の保管場所変更。status=1（保管中）の備品のみ対象）。
     */
    int updateStorageLocation(@Param("id") Long id, @Param("storageLocationId") Long storageLocationId);

    /**
     * 備品の現在の状態・保管場所を同時に更新する（退去時備品処理、02-5）。
     * storageLocationIdはnullを許容する（廃棄・次回利用の場合は保管場所をクリアする）。
     */
    int updateStatusAndStorageLocation(@Param("id") Long id,
                                        @Param("status") Integer status,
                                        @Param("storageLocationId") Long storageLocationId);
}
