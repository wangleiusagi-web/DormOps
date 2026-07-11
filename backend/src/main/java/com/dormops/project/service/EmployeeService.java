package com.dormops.project.service;

import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.EmployeeQueryDTO;
import com.dormops.project.entity.dto.EmployeeSaveDTO;
import com.dormops.project.entity.vo.EmployeeVO;

/**
 * 入居者管理業務インターフェース。
 */
public interface EmployeeService {

    /**
     * 入居者一覧をページングして取得する。
     */
    PageResult<EmployeeVO> getEmployeeList(EmployeeQueryDTO queryDTO);

    /**
     * 入居者詳細を取得する。
     */
    EmployeeVO getEmployeeDetail(Long id);

    /**
     * 入居者を新規登録する。
     *
     * @return 新規登録した社員ID
     */
    Long createEmployee(EmployeeSaveDTO saveDTO);

    /**
     * 入居者を更新する。{@code firstDormitoryDate}は本APIでは変更しない（不可変の業務制約）。
     */
    void updateEmployee(Long id, EmployeeSaveDTO saveDTO);

    /**
     * 入居者を論理削除する。
     */
    void deleteEmployee(Long id);
}
