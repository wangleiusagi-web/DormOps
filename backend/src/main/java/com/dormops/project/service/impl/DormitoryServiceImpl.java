package com.dormops.project.service.impl;

import com.dormops.project.constant.DormitoryMessageConstant;
import com.dormops.project.entity.Dormitory;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.DormitoryQueryDTO;
import com.dormops.project.entity.dto.DormitorySaveDTO;
import com.dormops.project.entity.vo.DormitoryVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.DormitoryMapper;
import com.dormops.project.mapper.RoomMapper;
import com.dormops.project.service.DormitoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 寮管理業務実装クラス。
 */
@Service
public class DormitoryServiceImpl implements DormitoryService {

    @Autowired
    private DormitoryMapper dormitoryMapper;

    @Autowired
    private RoomMapper roomMapper;

    /**
     * 寮一覧をページングして取得する。
     */
    @Override
    public PageResult<DormitoryVO> getDormitoryList(DormitoryQueryDTO queryDTO) {
        long total = dormitoryMapper.countByCondition(queryDTO);
        List<Dormitory> dormitories = dormitoryMapper.selectByCondition(queryDTO);
        List<DormitoryVO> voList = new ArrayList<>(dormitories.size());
        for (Dormitory dormitory : dormitories) {
            voList.add(convertToVO(dormitory));
        }
        return new PageResult<>(total, voList);
    }

    /**
     * 寮詳細を取得する。存在しない場合は業務例外をスローする。
     */
    @Override
    public DormitoryVO getDormitoryDetail(Long id) {
        Dormitory dormitory = findDormitoryOrThrow(id);
        return convertToVO(dormitory);
    }

    /**
     * 寮を新規登録する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDormitory(DormitorySaveDTO saveDTO) {
        Dormitory dormitory = new Dormitory();
        copyToEntity(saveDTO, dormitory);
        dormitoryMapper.insert(dormitory);
        return dormitory.getId();
    }

    /**
     * 寮を更新する。寮種別を変更しようとした場合、当該寮に紐づく有効な入居履歴が
     * 1件以上存在すれば変更不可とする（02-2.4の業務制約）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDormitory(Long id, DormitorySaveDTO saveDTO) {
        Dormitory existing = findDormitoryOrThrow(id);
        validateDormitoryTypeChange(existing, saveDTO.getDormitoryType());

        Dormitory dormitory = new Dormitory();
        dormitory.setId(id);
        copyToEntity(saveDTO, dormitory);
        dormitoryMapper.update(dormitory);
    }

    /**
     * 寮を論理削除する。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDormitory(Long id) {
        findDormitoryOrThrow(id);
        dormitoryMapper.deleteById(id);
    }

    /**
     * 寮種別変更の可否を検証する。変更がある場合のみ入居履歴の存在をチェックする。
     */
    private void validateDormitoryTypeChange(Dormitory existing, Integer newDormitoryType) {
        boolean typeChanged = !existing.getDormitoryType().equals(newDormitoryType);
        if (!typeChanged) {
            return;
        }
        long occupancyCount = dormitoryMapper.countOccupancyHistoryByDormitoryId(existing.getId());
        if (occupancyCount > 0) {
            throw new BusinessException(DormitoryMessageConstant.DORMITORY_TYPE_CHANGE_FORBIDDEN);
        }
    }

    /**
     * 寮IDから有効な寮を取得する。存在しない場合は業務例外をスローする。
     */
    private Dormitory findDormitoryOrThrow(Long id) {
        Dormitory dormitory = dormitoryMapper.selectById(id);
        if (dormitory == null) {
            throw new BusinessException(DormitoryMessageConstant.DORMITORY_NOT_FOUND);
        }
        return dormitory;
    }

    /**
     * DTOの内容をエンティティにコピーする。
     */
    private void copyToEntity(DormitorySaveDTO saveDTO, Dormitory dormitory) {
        dormitory.setDormitoryName(saveDTO.getDormitoryName());
        dormitory.setAddress(saveDTO.getAddress());
        dormitory.setLayout(saveDTO.getLayout());
        dormitory.setDormitoryType(saveDTO.getDormitoryType());
        dormitory.setRemark(saveDTO.getRemark());
    }

    /**
     * エンティティをVOに変換する。寮種別変更可否（dormitoryTypeChangeable）は
     * 当該寮に紐づく有効な入居履歴の件数から算出する（02-2.4の業務制約）。
     */
    private DormitoryVO convertToVO(Dormitory dormitory) {
        DormitoryVO vo = new DormitoryVO();
        vo.setId(dormitory.getId());
        vo.setDormitoryName(dormitory.getDormitoryName());
        vo.setAddress(dormitory.getAddress());
        vo.setLayout(dormitory.getLayout());
        vo.setDormitoryType(dormitory.getDormitoryType());
        vo.setRemark(dormitory.getRemark());
        vo.setDormitoryTypeChangeable(isDormitoryTypeChangeable(dormitory.getId()));

        int roomCount = (int) roomMapper.selectRoomCountByDormitoryId(dormitory.getId());
        int totalCapacity = (int) roomMapper.selectTotalCapacityByDormitoryId(dormitory.getId());
        int occupantCount = (int) dormitoryMapper.countActiveOccupantsByDormitoryId(dormitory.getId());
        vo.setRoomCount(roomCount);
        vo.setTotalCapacity(totalCapacity);
        vo.setOccupantCount(occupantCount);
        vo.setOccupancyRate(totalCapacity > 0 ? Math.round(occupantCount * 100f / totalCapacity) : 0);
        return vo;
    }

    /**
     * 寮種別変更可否を判定する。当該寮に紐づく有効な入居履歴が1件も存在しない場合のみtrueを返す。
     */
    private boolean isDormitoryTypeChangeable(Long dormitoryId) {
        long occupancyCount = dormitoryMapper.countOccupancyHistoryByDormitoryId(dormitoryId);
        return occupancyCount == 0;
    }
}
