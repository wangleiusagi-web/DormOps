package com.dormops.project.entity.common;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * ページネーション共通レスポンスエンティティ。
 * 一覧取得系APIの {@code data.total} ／ {@code data.list} 構造に対応する。
 *
 * @param <T> 一覧データの要素型（VO）
 */
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 検索条件に合致する総件数。
     */
    private Long total;

    /**
     * 当該ページのデータ配列。
     */
    private List<T> list;

    public PageResult() {
        this.total = 0L;
        this.list = Collections.emptyList();
    }

    public PageResult(Long total, List<T> list) {
        this.total = total;
        this.list = (list == null) ? Collections.emptyList() : list;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = (list == null) ? Collections.emptyList() : list;
    }
}
