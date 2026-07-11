package com.dormops.project.service.impl;

import com.dormops.project.constant.RoomMessageConstant;
import com.dormops.project.constant.RoomStatusConstant;
import com.dormops.project.entity.Room;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.RoomQueryDTO;
import com.dormops.project.entity.dto.RoomSaveDTO;
import com.dormops.project.entity.dto.RoomVacancyQueryDTO;
import com.dormops.project.entity.vo.RoomVO;
import com.dormops.project.entity.vo.RoomVacancyVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.DormitoryMapper;
import com.dormops.project.mapper.RoomMapper;
import com.dormops.project.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 部屋管理業務実装クラス。
 */
@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private DormitoryMapper dormitoryMapper;

    /**
     * 部屋一覧をページングして取得する。
     */
    @Override
    public PageResult<RoomVO> getRoomList(RoomQueryDTO queryDTO) {
        long total = roomMapper.countByCondition(queryDTO);
        List<Room> rooms = roomMapper.selectByCondition(queryDTO);
        List<RoomVO> voList = new ArrayList<>(rooms.size());
        for (Room room : rooms) {
            voList.add(convertToVO(room));
        }
        return new PageResult<>(total, voList);
    }

    /**
     * 部屋詳細を取得する。存在しない場合は業務例外をスローする。
     */
    @Override
    public RoomVO getRoomDetail(Long id) {
        Room room = findRoomOrThrow(id);
        return convertToVO(room);
    }

    /**
     * 部屋を新規登録する。所属する寮の存在を検証し、寮単位の部屋番号（room_no）を自動採番する
     * （2026-06-23、06_課題一覧.md No.11。ユーザーは入力不要、寮内の連番として自動付与）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRoom(RoomSaveDTO saveDTO) {
        validateDormitoryExists(saveDTO.getDormitoryId());

        Room room = new Room();
        copyToEntity(saveDTO, room);
        room.setRoomNo(roomMapper.selectNextRoomNo(saveDTO.getDormitoryId()));
        roomMapper.insert(room);
        return room.getId();
    }

    /**
     * 部屋を更新する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoom(Long id, RoomSaveDTO saveDTO) {
        findRoomOrThrow(id);
        validateDormitoryExists(saveDTO.getDormitoryId());

        Room room = new Room();
        room.setId(id);
        copyToEntity(saveDTO, room);
        roomMapper.update(room);
    }

    /**
     * 部屋を論理削除する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoom(Long id) {
        findRoomOrThrow(id);
        roomMapper.deleteById(id);
    }

    /**
     * 空き室一覧を取得する。02-4・02-4.1の判定ロジックはMapper側のSQLで実現する。
     */
    @Override
    public List<RoomVacancyVO> getVacantRooms(RoomVacancyQueryDTO queryDTO) {
        return roomMapper.selectVacantRooms(queryDTO);
    }

    /**
     * 所属する寮が存在するかを検証する。
     */
    private void validateDormitoryExists(Long dormitoryId) {
        if (dormitoryMapper.selectById(dormitoryId) == null) {
            throw new BusinessException(RoomMessageConstant.DORMITORY_NOT_FOUND);
        }
    }

    /**
     * 部屋IDから有効な部屋を取得する。存在しない場合は業務例外をスローする。
     */
    private Room findRoomOrThrow(Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException(RoomMessageConstant.ROOM_NOT_FOUND);
        }
        return room;
    }

    /**
     * DTOの内容をエンティティにコピーする。
     */
    private void copyToEntity(RoomSaveDTO saveDTO, Room room) {
        room.setDormitoryId(saveDTO.getDormitoryId());
        room.setRoomName(saveDTO.getRoomName());
        room.setArea(saveDTO.getArea());
        room.setCapacity(saveDTO.getCapacity());
        room.setDailyBaseRent(saveDTO.getDailyBaseRent());
        room.setHasAircon(saveDTO.getHasAircon() == null ? 0 : saveDTO.getHasAircon());
    }

    /**
     * エンティティをVOに変換する（寮名称を結合、現在の状況を算出）。
     * 状況は有効な入居履歴の件数と定員の比較から3値判定する（06_課題一覧.md No.27）。
     */
    private RoomVO convertToVO(Room room) {
        RoomVO vo = new RoomVO();
        vo.setId(room.getId());
        vo.setDormitoryId(room.getDormitoryId());
        vo.setDormitoryName(roomMapper.selectDormitoryNameByRoomId(room.getId()));
        vo.setRoomNo(room.getRoomNo());
        vo.setRoomName(room.getRoomName());
        vo.setArea(room.getArea());
        vo.setCapacity(room.getCapacity());
        vo.setDailyBaseRent(room.getDailyBaseRent());
        vo.setHasAircon(room.getHasAircon());
        long activeCount = roomMapper.countActiveOccupantsByRoomId(room.getId());
        vo.setStatus(RoomStatusConstant.resolve(activeCount, room.getCapacity()));
        vo.setActiveOccupantCount((int) activeCount);
        return vo;
    }
}
