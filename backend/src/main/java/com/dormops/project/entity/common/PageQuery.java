package com.dormops.project.entity.common;

import java.io.Serializable;

/**
 * ページネーション共通リクエストパラメータの基底クラス。
 * 一覧取得系DTOはこのクラスを継承し、{@code page}／{@code size}を共通項目として持つ。
 */
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ページ番号（デフォルト1）。
     */
    private Integer page = 1;

    /**
     * 1ページあたりの件数（デフォルト10）。
     */
    private Integer size = 10;

    /**
     * MyBatisのLIMIT句で使用するOFFSET値を算出する。
     */
    public int getOffset() {
        int currentPage = (this.page == null || this.page < 1) ? 1 : this.page;
        int pageSize = getLimit();
        return (currentPage - 1) * pageSize;
    }

    /**
     * MyBatisのLIMIT句で使用する件数を算出する。
     */
    public int getLimit() {
        return (this.size == null || this.size < 1) ? 10 : this.size;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
