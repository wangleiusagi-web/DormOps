package com.dormops.project.service;

import com.dormops.project.entity.dto.RentFeeCalculateDTO;
import com.dormops.project.entity.dto.RentFeeConfirmDTO;
import com.dormops.project.entity.dto.RentFeeQueryDTO;
import com.dormops.project.entity.vo.RentFeeCalculateResultVO;
import com.dormops.project.entity.vo.RentFeeConfirmResultVO;
import com.dormops.project.entity.vo.RentFeeVO;

import java.util.List;

/**
 * 寮費管理業務インターフェース。
 */
public interface RentFeeService {

    /**
     * 寮費一覧を取得する（対象年月単位の参照運用のためページングは行わない）。
     */
    List<RentFeeVO> getRentFeeList(RentFeeQueryDTO queryDTO);

    /**
     * 対象年月の寮費を一括算定する。02_業務ロジック詳細設計書.md 1.2節のアルゴリズムに従う。
     */
    RentFeeCalculateResultVO calculateRentFees(RentFeeCalculateDTO calculateDTO);

    /**
     * 選択した寮費を確定する。
     */
    RentFeeConfirmResultVO confirmRentFees(RentFeeConfirmDTO confirmDTO);

    /**
     * 確定済みの寮費を未確定に戻す。
     */
    void unlockRentFee(Long id);
}
