package com.dormops.project.entity.dto;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 寮費確定リクエストDTO（複数ID一括）。
 */
public class RentFeeConfirmDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 確定対象の寮費ID配列。
     */
    @NotEmpty(message = "確定する行を選択してください")
    private List<Long> rentFeeIds;

    public List<Long> getRentFeeIds() {
        return rentFeeIds;
    }

    public void setRentFeeIds(List<Long> rentFeeIds) {
        this.rentFeeIds = rentFeeIds;
    }
}
