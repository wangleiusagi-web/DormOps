package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel取込における寮ブロックのパース結果（内部処理用モデル兼プレビューAPIのレスポンス単位）。
 * 05_Excel取込詳細仕様書.md 1.1節の「寮単位ブロック」に対応する。
 */
public class ExcelImportDormitoryBlockVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ブロックの出現順（0始まり、確定時のキーとして使用）。
     */
    private Integer blockIndex;

    /**
     * 寮名称。
     */
    private String dormitoryName;

    /**
     * 住所（郵便番号結合済み、05の1.1節）。
     */
    private String address;

    /**
     * 寮種別：プレビュー取得時は常にnull（画面上で個別設定）。
     */
    private Integer dormitoryType;

    /**
     * 当該ブロックの部屋データ行一覧。
     */
    private List<ExcelImportRoomRowVO> rooms = new ArrayList<>();

    public Integer getBlockIndex() {
        return blockIndex;
    }

    public void setBlockIndex(Integer blockIndex) {
        this.blockIndex = blockIndex;
    }

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getDormitoryType() {
        return dormitoryType;
    }

    public void setDormitoryType(Integer dormitoryType) {
        this.dormitoryType = dormitoryType;
    }

    public List<ExcelImportRoomRowVO> getRooms() {
        return rooms;
    }

    public void setRooms(List<ExcelImportRoomRowVO> rooms) {
        this.rooms = rooms;
    }
}
