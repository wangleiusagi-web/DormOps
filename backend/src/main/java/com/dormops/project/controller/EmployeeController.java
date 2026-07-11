package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.EmployeeQueryDTO;
import com.dormops.project.entity.dto.EmployeeSaveDTO;
import com.dormops.project.entity.vo.EmployeeVO;
import com.dormops.project.service.EmployeeService;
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

/**
 * 入居者管理コントローラー。
 * 入居者（社員）マスタの検索・登録・更新・論理削除APIを提供する。
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 入居者一覧取得API。
     *
     * @param queryDTO 検索条件（page, size, employeeName, employeeType, gender）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<EmployeeVO>> getEmployeeList(EmployeeQueryDTO queryDTO) {
        PageResult<EmployeeVO> pageResult = employeeService.getEmployeeList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }

    /**
     * 入居者詳細取得API。
     *
     * @param id 社員ID（パスパラメータ）
     * @return 入居者詳細
     */
    @GetMapping("/{id}")
    public Result<EmployeeVO> getEmployeeDetail(@PathVariable Long id) {
        EmployeeVO employeeVO = employeeService.getEmployeeDetail(id);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, employeeVO);
    }

    /**
     * 入居者新規登録API。
     *
     * @param saveDTO 入居者登録リクエストパラメータ
     * @return 新規登録した社員ID
     */
    @PostMapping
    public Result<Long> createEmployee(@Valid @RequestBody EmployeeSaveDTO saveDTO) {
        Long id = employeeService.createEmployee(saveDTO);
        return Result.success(CommonMessageConstant.CREATE_SUCCESS, id);
    }

    /**
     * 入居者更新API。
     *
     * @param id      社員ID（パスパラメータ）
     * @param saveDTO 入居者更新リクエストパラメータ
     */
    @PutMapping("/{id}")
    public Result<Void> updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeSaveDTO saveDTO) {
        employeeService.updateEmployee(id, saveDTO);
        return Result.success(CommonMessageConstant.UPDATE_SUCCESS, null);
    }

    /**
     * 入居者論理削除API。
     *
     * @param id 社員ID（パスパラメータ）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return Result.success(CommonMessageConstant.DELETE_SUCCESS, null);
    }
}
