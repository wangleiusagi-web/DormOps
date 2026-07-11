package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.RoomQueryDTO;
import com.dormops.project.entity.dto.RoomSaveDTO;
import com.dormops.project.entity.dto.RoomVacancyQueryDTO;
import com.dormops.project.entity.vo.RoomVO;
import com.dormops.project.entity.vo.RoomVacancyVO;

import java.util.List;

/**
 * 部屋管理業務インターフェース。
 */
public interface RoomService {

    /**
     * 部屋一覧をページングして取得する（寮ID条件対応）。
     */
    PageResult<RoomVO> getRoomList(RoomQueryDTO queryDTO);

    /**
     * 部屋詳細を取得する。
     */
    RoomVO getRoomDetail(Long id);

    /**
     * 部屋を新規登録する。
     *
     * @return 新規登録した部屋ID
     */
    Long createRoom(RoomSaveDTO saveDTO);

    /**
     * 部屋を更新する。
     */
    void updateRoom(Long id, RoomSaveDTO saveDTO);

    /**
     * 部屋を論理削除する。
     */
    void deleteRoom(Long id);

    /**
     * 空き室一覧を取得する（性別条件対応）。
     */
    List<RoomVacancyVO> getVacantRooms(RoomVacancyQueryDTO queryDTO);
}
