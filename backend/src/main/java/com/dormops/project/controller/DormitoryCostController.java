package com.dormops.project.controller;

import com.dormops.project.constant.CommonMessageConstant;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.common.Result;
import com.dormops.project.entity.dto.DormitoryCostQueryDTO;
import com.dormops.project.entity.dto.DormitoryCostSaveDTO;
import com.dormops.project.entity.vo.DormitoryCostVO;
import com.dormops.project.service.DormitoryCostService;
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
import java.math.BigDecimal;

/**
 * 寮コスト管理コントローラー。
 * 入居者から徴収する寮費（rent_fee）とは別に、会社が実際に支払う賃貸コストの
 * 検索・登録・更新・論理削除APIを提供する（2026-06-24、06_課題一覧.md No.0048で追加）。
 */
@RestController
@RequestMapping("/api/dormitory-costs")
public class DormitoryCostController {

    @Autowired
    private DormitoryCostService dormitoryCostService;

    /**
     * 当月の全寮の合計金額取得API（S02ダッシュボードKPI「当月の寮の総コスト」用）。
     * パス固定文字列のため、可変パスパラメータ {@code /{id}} よりも先にマッチさせる必要がある。
     *
     * @return 当月の合計金額（円）
     */
    @GetMapping("/monthly-total-amount")
    public Result<BigDecimal> getMonthlyTotalAmount() {
        BigDecimal amount = dormitoryCostService.getMonthlyTotalAmount();
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, amount);
    }

    /**
     * 寮コスト一覧取得API（検索・ページング）。
     *
     * @param queryDTO 検索条件（page, size, dormitoryId, targetYearMonth）
     * @return ページング結果
     */
    @GetMapping
    public Result<PageResult<DormitoryCostVO>> getDormitoryCostList(DormitoryCostQueryDTO queryDTO) {
        PageResult<DormitoryCostVO> pageResult = dormitoryCostService.getDormitoryCostList(queryDTO);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, pageResult);
    }

    /**
     * 寮コスト詳細取得API。
     *
     * @param id 寮コストID（パスパラメータ）
     * @return 寮コスト詳細
     */
    @GetMapping("/{id}")
    public Result<DormitoryCostVO> getDormitoryCostDetail(@PathVariable Long id) {
        DormitoryCostVO vo = dormitoryCostService.getDormitoryCostDetail(id);
        return Result.success(CommonMessageConstant.QUERY_SUCCESS, vo);
    }

    /**
     * 寮コスト新規登録API。
     *
     * @param saveDTO 寮コスト登録リクエストパラメータ
     * @return 新規登録した寮コストID
     */
    @PostMapping
    public Result<Long> createDormitoryCost(@Valid @RequestBody DormitoryCostSaveDTO saveDTO) {
        Long id = dormitoryCostService.createDormitoryCost(saveDTO);
        return Result.success(CommonMessageConstant.CREATE_SUCCESS, id);
    }

    /**
     * 寮コスト更新API（寮・対象年月は変更不可）。
     *
     * @param id      寮コストID（パスパラメータ）
     * @param saveDTO 寮コスト更新リクエストパラメータ
     */
    @PutMapping("/{id}")
    public Result<Void> updateDormitoryCost(@PathVariable Long id, @Valid @RequestBody DormitoryCostSaveDTO saveDTO) {
        dormitoryCostService.updateDormitoryCost(id, saveDTO);
        return Result.success(CommonMessageConstant.UPDATE_SUCCESS, null);
    }

    /**
     * 寮コスト論理削除API。
     *
     * @param id 寮コストID（パスパラメータ）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDormitoryCost(@PathVariable Long id) {
        dormitoryCostService.deleteDormitoryCost(id);
        return Result.success(CommonMessageConstant.DELETE_SUCCESS, null);
    }
}
