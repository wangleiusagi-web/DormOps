package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.RoomQueryDTO;
import com.dormops.project.entity.dto.RoomSaveDTO;
import com.dormops.project.entity.dto.RoomVacancyQueryDTO;
import com.dormops.project.entity.vo.RoomVO;
import com.dormops.project.entity.vo.RoomVacancyVO;
import com.dormops.project.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 部屋管理コントローラー。
 * 部屋マスタの検索・登録・更新・論理削除APIに加え、空き室一覧取得APIを提供する。
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    /**
     * 空き室一覧取得API（性別条件対応）。
     * パス固定文字列のため、可変パスパラメータ {@code /{id}} よりも先にマッチさせる必要がある。
     *
     * @param queryDTO 検索条件（dormitoryId, gender）
     * @return 空き室一覧
     */
    @GetMapping("/vacancies")
    public Result<List<RoomVacancyVO>> getVacantRooms(RoomVacancyQueryDTO queryDTO) {
        List<RoomVacancyVO> vacancyList = roomService.getVacantRooms(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, vacancyList);
    }

    /**
     * 部屋一覧取得API（dormitoryId条件）。
     *
     * @param queryDTO 検索条件（page, size, dormitoryId）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<RoomVO>> getRoomList(RoomQueryDTO queryDTO) {
        PageResult<RoomVO> pageResult = roomService.getRoomList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }

    /**
     * 部屋詳細取得API。
     *
     * @param id 部屋ID（パスパラメータ）
     * @return 部屋詳細
     */
    @GetMapping("/{id}")
    public Result<RoomVO> getRoomDetail(@PathVariable Long id) {
        RoomVO roomVO = roomService.getRoomDetail(id);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, roomVO);
    }

    /**
     * 部屋新規登録API。
     *
     * @param saveDTO 部屋登録リクエストパラメータ
     * @return 新規登録した部屋ID
     */
    @PostMapping
    public Result<Long> createRoom(@Valid @RequestBody RoomSaveDTO saveDTO) {
        Long id = roomService.createRoom(saveDTO);
        return Result.success(CommonMessageConstant.CREATE_SUCCESS, id);
    }

    /**
     * 部屋更新API。
     *
     * @param id      部屋ID（パスパラメータ）
     * @param saveDTO 部屋更新リクエストパラメータ
     */
    @PutMapping("/{id}")
    public Result<Void> updateRoom(@PathVariable Long id, @Valid @RequestBody RoomSaveDTO saveDTO) {
        roomService.updateRoom(id, saveDTO);
        return Result.success(CommonMessageConstant.UPDATE_SUCCESS, null);
    }

    /**
     * 部屋論理削除API。
     *
     * @param id 部屋ID（パスパラメータ）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return Result.success(CommonMessageConstant.DELETE_SUCCESS, null);
    }
}
