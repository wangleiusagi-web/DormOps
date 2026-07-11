package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.OperationLogQueryDTO;
import com.dormops.project.entity.vo.OperationLogVO;
import com.dormops.project.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作ログコントローラー。
 * 入退寮・寮費決定・備品処理の操作履歴一覧を取得するAPIを提供する。
 */
@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 操作ログ一覧取得API。
     *
     * @param queryDTO 検索条件（page, size, operationType, startDate, endDate）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<OperationLogVO>> getOperationLogList(OperationLogQueryDTO queryDTO) {
        PageResult<OperationLogVO> pageResult = operationLogService.getOperationLogList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }
}
