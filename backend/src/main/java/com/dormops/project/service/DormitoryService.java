package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.DormitoryQueryDTO;
import com.dormops.project.entity.dto.DormitorySaveDTO;
import com.dormops.project.entity.vo.DormitoryVO;

/**
 * 寮管理業務インターフェース。
 */
public interface DormitoryService {

    /**
     * 寮一覧をページングして取得する。
     */
    PageResult<DormitoryVO> getDormitoryList(DormitoryQueryDTO queryDTO);

    /**
     * 寮詳細を取得する。
     */
    DormitoryVO getDormitoryDetail(Long id);

    /**
     * 寮を新規登録する。
     *
     * @return 新規登録した寮ID
     */
    Long createDormitory(DormitorySaveDTO saveDTO);

    /**
     * 寮を更新する。寮種別変更時は入居履歴の存在チェックを行う。
     */
    void updateDormitory(Long id, DormitorySaveDTO saveDTO);

    /**
     * 寮を論理削除する。
     */
    void deleteDormitory(Long id);
}
