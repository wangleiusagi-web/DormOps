package com.dormops.project.mapper;

import com.dormops.project.entity.AssetDispositionHistory;
import com.dormops.project.entity.dto.AssetDispositionQueryDTO;
import com.dormops.project.entity.vo.AssetDispositionHistoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 備品処理履歴永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface AssetDispositionHistoryMapper {

    /**
     * 検索条件に合致する備品処理履歴一覧を取得する（備品名称・保管場所名称を結合）。
     * 1件の退去イベントあたりの件数は限定的なためページングは行わない。
     */
    List<AssetDispositionHistoryVO> selectByCondition(@Param("query") AssetDispositionQueryDTO query);

    /**
     * 備品処理履歴を1件登録する。
     */
    int insert(AssetDispositionHistory assetDispositionHistory);
}
