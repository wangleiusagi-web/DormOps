package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.DormitoryQueryDTO;
import com.dormops.project.entity.dto.DormitorySaveDTO;
import com.dormops.project.entity.vo.DormitoryVO;
import com.dormops.project.service.DormitoryService;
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
 * 寮管理コントローラー。
 * 寮（戸）マスタの検索・登録・更新・論理削除APIを提供する。
 */
@RestController
@RequestMapping("/api/dormitories")
public class DormitoryController {

    @Autowired
    private DormitoryService dormitoryService;

    /**
     * 寮一覧取得API（検索・ページング）。
     *
     * @param queryDTO 検索条件（page, size, dormitoryName, dormitoryType）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<DormitoryVO>> getDormitoryList(DormitoryQueryDTO queryDTO) {
        PageResult<DormitoryVO> pageResult = dormitoryService.getDormitoryList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }

    /**
     * 寮詳細取得API。
     *
     * @param id 寮ID（パスパラメータ）
     * @return 寮詳細
     */
    @GetMapping("/{id}")
    public Result<DormitoryVO> getDormitoryDetail(@PathVariable Long id) {
        DormitoryVO dormitoryVO = dormitoryService.getDormitoryDetail(id);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, dormitoryVO);
    }

    /**
     * 寮新規登録API。
     *
     * @param saveDTO 寮登録リクエストパラメータ
     * @return 新規登録した寮ID
     */
    @PostMapping
    public Result<Long> createDormitory(@Valid @RequestBody DormitorySaveDTO saveDTO) {
        Long id = dormitoryService.createDormitory(saveDTO);
        return Result.success(CommonMessageConstant.CREATE_SUCCESS, id);
    }

    /**
     * 寮更新API。
     *
     * @param id      寮ID（パスパラメータ）
     * @param saveDTO 寮更新リクエストパラメータ
     */
    @PutMapping("/{id}")
    public Result<Void> updateDormitory(@PathVariable Long id, @Valid @RequestBody DormitorySaveDTO saveDTO) {
        dormitoryService.updateDormitory(id, saveDTO);
        return Result.success(CommonMessageConstant.UPDATE_SUCCESS, null);
    }

    /**
     * 寮論理削除API。
     *
     * @param id 寮ID（パスパラメータ）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDormitory(@PathVariable Long id) {
        dormitoryService.deleteDormitory(id);
        return Result.success(CommonMessageConstant.DELETE_SUCCESS, null);
    }
}
