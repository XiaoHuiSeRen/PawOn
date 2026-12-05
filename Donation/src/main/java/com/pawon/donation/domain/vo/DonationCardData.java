package com.pawon.donation.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DonationCardData {
    private Long totalDonationsCount;
    private BigDecimal totalDonationsAmount;
    private Long totalDonationsUsersCount;
}
