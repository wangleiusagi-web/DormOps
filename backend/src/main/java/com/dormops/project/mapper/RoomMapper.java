package com.dormops.project.mapper;

import com.dormops.project.entity.Room;
import com.dormops.project.entity.dto.RoomQueryDTO;
import com.dormops.project.entity.dto.RoomVacancyQueryDTO;
import com.dormops.project.entity.vo.RoomVacancyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部屋永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface RoomMapper {

    /**
     * 検索条件に合致する部屋の総件数を取得する。
     */
    long countByCondition(@Param("query") RoomQueryDTO query);

    /**
     * 検索条件に合致する部屋一覧をページングして取得する（寮名称を結合）。
     */
    List<Room> selectByCondition(@Param("query") RoomQueryDTO query);

    /**
     * 部屋IDから1件取得する（論理削除済みは除外）。
     */
    Room selectById(@Param("id") Long id);

    /**
     * 寮名称を結合した部屋情報を取得する（VO組立用）。
     */
    String selectDormitoryNameByRoomId(@Param("id") Long id);

    /**
     * 寮内の次の部屋番号を算出する（2026-06-23、06_課題一覧.md No.11で追加。新規登録時のroom_no自動採番に使用）。
     * 論理削除済みの部屋も含めてMAXを取ることで、削除済みのroom_noを再利用しない。
     */
    Integer selectNextRoomNo(@Param("dormitoryId") Long dormitoryId);

    /**
     * 部屋を1件登録する。
     */
    int insert(Room room);

    /**
     * 部屋を1件更新する。
     */
    int update(Room room);

    /**
     * 部屋を1件論理削除する。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 空き室一覧を取得する（性別条件対応、04-4.1の業務ロジックに対応）。
     */
    List<RoomVacancyVO> selectVacantRooms(@Param("query") RoomVacancyQueryDTO query);

    /**
     * 部屋IDから現在日時点で有効な入居履歴の件数を取得する
     * （2026-06-23、06_課題一覧.md No.27でisVacant()から変更。定員超過判定にはvacant/occupied
     * の2値では不足するため、件数を取得し{@code RoomStatusConstant.resolve()}で3値判定する）。
     */
    long countActiveOccupantsByRoomId(@Param("id") Long id);

    /**
     * 寮IDから当該寮に紐づく部屋数を取得する（2026-06-24、06_課題一覧.md No.0042で追加）。
     */
    long selectRoomCountByDormitoryId(@Param("dormitoryId") Long dormitoryId);

    /**
     * 寮IDから当該寮に紐づく部屋の定員合計を取得する（2026-06-24、06_課題一覧.md No.0042で追加）。
     */
    long selectTotalCapacityByDormitoryId(@Param("dormitoryId") Long dormitoryId);
}
