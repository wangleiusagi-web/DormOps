package com.dormops.project.mapper;

import com.dormops.project.entity.Employee;
import com.dormops.project.entity.dto.EmployeeQueryDTO;
import com.dormops.project.entity.vo.EmployeeCurrentOccupancyVO;
import com.dormops.project.entity.vo.EmployeeLastOccupancyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 入居者（社員）永続化層インターフェース。
 * データベースとのCRUDのみを行い、業務ロジックは含まない。
 */
@Mapper
public interface EmployeeMapper {

    /**
     * 検索条件に合致する入居者の総件数を取得する。
     */
    long countByCondition(@Param("query") EmployeeQueryDTO query);

    /**
     * 検索条件に合致する入居者一覧をページングして取得する。
     */
    List<Employee> selectByCondition(@Param("query") EmployeeQueryDTO query);

    /**
     * 社員IDから1件取得する（論理削除済みは除外）。
     */
    Employee selectById(@Param("id") Long id);

    /**
     * 入居者を1件登録する。
     */
    int insert(Employee employee);

    /**
     * 入居者を1件更新する。
     */
    int update(Employee employee);

    /**
     * 入居者を1件論理削除する。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 初めて寮を使用した入寮日を設定する（入寮登録時、未設定の場合のみ呼び出される）。
     */
    int updateFirstDormitoryDate(@Param("id") Long id, @Param("firstDormitoryDate") LocalDate firstDormitoryDate);

    /**
     * 社員IDから現在有効な入居履歴（退寮日未設定）の寮名称・部屋名称を取得する（2026-06-23追加）。
     * 現在有効な入居履歴が存在しない場合は{@code null}を返す。
     */
    EmployeeCurrentOccupancyVO selectCurrentOccupancyByEmployeeId(@Param("employeeId") Long employeeId);

    /**
     * 社員IDから直近の入退寮日（入寮日が最も新しい1件、現在有効か否かを問わない）を取得する
     * （2026-06-23、06_課題一覧.md No.31で追加）。入居履歴が1件も存在しない場合は{@code null}を返す。
     */
    EmployeeLastOccupancyVO selectLastOccupancyByEmployeeId(@Param("employeeId") Long employeeId);
}
