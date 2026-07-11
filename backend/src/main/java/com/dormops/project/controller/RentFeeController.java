package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.constant.RentFeeMessageConstant;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.RentFeeCalculateDTO;
import com.dormops.project.entity.dto.RentFeeConfirmDTO;
import com.dormops.project.entity.dto.RentFeeQueryDTO;
import com.dormops.project.entity.vo.RentFeeCalculateResultVO;
import com.dormops.project.entity.vo.RentFeeConfirmResultVO;
import com.dormops.project.entity.vo.RentFeeVO;
import com.dormops.project.service.RentFeeService;
import org.springframework.beans.factory.annotation.Autowired;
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
 * 寮費管理コントローラー。
 * 入居者から徴収する寮費の一覧取得・一括算定・確定・確定解除APIを提供する。
 */
@RestController
@RequestMapping("/api/rent-fees")
public class RentFeeController {

    @Autowired
    private RentFeeService rentFeeService;

    /**
     * 寮費一覧取得API。
     *
     * @param queryDTO 検索条件（fromYearMonth／toYearMonth、2026-06-25 No.0059で範囲指定に変更）
     * @return 寮費一覧
     */
    @GetMapping
    public Result<List<RentFeeVO>> getRentFeeList(RentFeeQueryDTO queryDTO) {
        List<RentFeeVO> list = rentFeeService.getRentFeeList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, list);
    }

    /**
     * 寮費一括算定API。
     *
     * @param calculateDTO 算定リクエストパラメータ（targetYearMonth）
     * @return 算定結果（算定件数・スキップ件数）
     */
    @PostMapping("/calculate")
    public Result<RentFeeCalculateResultVO> calculateRentFees(@Valid @RequestBody RentFeeCalculateDTO calculateDTO) {
        RentFeeCalculateResultVO result = rentFeeService.calculateRentFees(calculateDTO);
        String message = String.format(RentFeeMessageConstant.CALCULATE_SUCCESS_FORMAT,
                result.getCalculatedCount(), result.getSkippedCount());
        return Result.success(message, result);
    }

    /**
     * 寮費確定API（複数ID一括）。
     *
     * @param confirmDTO 確定リクエストパラメータ（rentFeeIds）
     * @return 確定結果（確定件数）
     */
    @PutMapping("/confirm")
    public Result<RentFeeConfirmResultVO> confirmRentFees(@Valid @RequestBody RentFeeConfirmDTO confirmDTO) {
        RentFeeConfirmResultVO result = rentFeeService.confirmRentFees(confirmDTO);
        String message = String.format(RentFeeMessageConstant.CONFIRM_SUCCESS_FORMAT, result.getConfirmedCount());
        return Result.success(message, result);
    }

    /**
     * 寮費確定解除API。
     *
     * @param id 寮費ID（パスパラメータ）
     */
    @PutMapping("/{id}/unlock")
    public Result<Void> unlockRentFee(@PathVariable Long id) {
        rentFeeService.unlockRentFee(id);
        return Result.success("確定を解除しました", null);
    }
}
