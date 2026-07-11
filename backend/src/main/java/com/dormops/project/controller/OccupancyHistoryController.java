package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.LongTermResidentQueryDTO;
import com.dormops.project.entity.dto.OccupancyCheckoutDTO;
import com.dormops.project.entity.dto.OccupancyHistoryQueryDTO;
import com.dormops.project.entity.dto.OccupancyHistorySaveDTO;
import com.dormops.project.entity.vo.CheckoutResultVO;
import com.dormops.project.entity.vo.LongTermResidentVO;
import com.dormops.project.entity.vo.MonthlyReceivableBreakdownVO;
import com.dormops.project.entity.vo.OccupancyHistoryVO;
import com.dormops.project.entity.vo.OccupancySaveResultVO;
import com.dormops.project.service.OccupancyHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * 入退寮管理コントローラー。
 * 入居履歴の検索・入寮登録・退寮確定・長期利用者一覧取得APIを提供する。
 */
@RestController
@RequestMapping("/api/occupancy-histories")
public class OccupancyHistoryController {

    @Autowired
    private OccupancyHistoryService occupancyHistoryService;

    /**
     * 長期利用者一覧取得API。
     * パス固定文字列のため、可変パスパラメータ {@code /{id}/checkout} よりも先にマッチさせる必要がある。
     *
     * @param queryDTO 検索条件（thresholdYears）
     * @return 長期利用者一覧
     */
    @GetMapping("/long-term-residents")
    public Result<List<LongTermResidentVO>> getLongTermResidents(LongTermResidentQueryDTO queryDTO) {
        List<LongTermResidentVO> residents = occupancyHistoryService.getLongTermResidents(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, residents);
    }

    /**
     * 当月の応収寮費合計取得API（2026-06-24、06_課題一覧.md No.0043で追加）。
     * パス固定文字列のため、可変パスパラメータ {@code /{id}} よりも先にマッチさせる必要がある。
     *
     * @return 当月の応収寮費合計（円）
     */
    @GetMapping("/monthly-receivable-amount")
    public Result<BigDecimal> getMonthlyReceivableAmount() {
        BigDecimal amount = occupancyHistoryService.getMonthlyReceivableAmount();
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, amount);
    }

    /**
     * 当月の応収寮費・入居者区分別内訳取得API（S02ダッシュボード円グラフ用、2026-06-27追加）。
     * パス固定文字列のため、可変パスパラメータよりも先にマッチさせる必要がある。
     *
     * @return 入居者区分別の応収寮費リスト（employeeType, amount）
     */
    @GetMapping("/monthly-receivable-breakdown")
    public Result<List<MonthlyReceivableBreakdownVO>> getMonthlyReceivableBreakdown() {
        List<MonthlyReceivableBreakdownVO> breakdown = occupancyHistoryService.getMonthlyReceivableBreakdown();
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, breakdown);
    }

    /**
     * 入居履歴一覧取得API。
     *
     * @param queryDTO 検索条件（page, size, employeeId, dormitoryId, status）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<OccupancyHistoryVO>> getOccupancyHistoryList(OccupancyHistoryQueryDTO queryDTO) {
        PageResult<OccupancyHistoryVO> pageResult = occupancyHistoryService.getOccupancyHistoryList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }

    /**
     * 入居履歴詳細取得API（2026-06-23追加）。S11（退寮処理画面）で対象情報を表示するために使用する。
     *
     * @param id 入居履歴ID（パスパラメータ）
     * @return 入居履歴詳細（社員名・寮名・部屋名を結合）
     */
    @GetMapping("/{id}")
    public Result<OccupancyHistoryVO> getOccupancyHistoryDetail(@PathVariable Long id) {
        OccupancyHistoryVO occupancyHistoryVO = occupancyHistoryService.getOccupancyHistoryDetail(id);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, occupancyHistoryVO);
    }

    /**
     * 入寮登録API。業務制約検証（重複入居チェック・性別整合チェック）を含む。
     *
     * @param saveDTO 入寮登録リクエストパラメータ
     * @return 登録結果（入居履歴ID・初回入寮日）
     */
    @PostMapping
    public Result<OccupancySaveResultVO> createOccupancyHistory(@Valid @RequestBody OccupancyHistorySaveDTO saveDTO) {
        OccupancySaveResultVO resultVO = occupancyHistoryService.createOccupancyHistory(saveDTO);
        return Result.success("入寮登録が完了しました", resultVO);
    }

    /**
     * 退寮確定API。
     *
     * @param id          入居履歴ID（パスパラメータ）
     * @param checkoutDTO 退寮確定リクエストパラメータ
     * @return 退寮確定結果
     */
    @PutMapping("/{id}/checkout")
    public Result<CheckoutResultVO> checkout(@PathVariable Long id, @Valid @RequestBody OccupancyCheckoutDTO checkoutDTO) {
        CheckoutResultVO resultVO = occupancyHistoryService.checkout(id, checkoutDTO);
        return Result.success("退寮確定が完了しました", resultVO);
    }
}
