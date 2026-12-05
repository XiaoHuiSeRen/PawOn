package com.pawon.donation.domain.vo;

import com.pawon.donation.domain.DonationOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
public class DonationOrderVo {

    private String orderNo;

    private String qrCodeUrl;

    private String status;

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class DonationOrderListVo extends DonationOrder {
        private String stationName;
    }
}
