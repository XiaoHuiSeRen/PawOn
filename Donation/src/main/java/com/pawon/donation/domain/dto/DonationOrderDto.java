package com.pawon.donation.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 创建捐赠订单 DTO
 */
@Data
@Schema(description = "创建捐赠订单")
public class DonationOrderDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String purpose;

    private BigDecimal amount;

    private Long stationId;

    private String name;

    private String phone;

    private String email;

    private Boolean anonymous;
}