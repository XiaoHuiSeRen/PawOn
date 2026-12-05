package com.pawon.sponsor.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SponsorOrderDto {

    private Long applicationId;
    private List<Long> animalIds;
    private String plan;
    private BigDecimal totalAmount;
}
