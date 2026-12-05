package com.pawon.pay.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 支付宝下单 DTO
 */
@Data
@Schema(description = "支付宝下单参数")
public class AlipayOrderDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String outTradeNo;

    private BigDecimal totalAmount;

    private String subject;

    /** 支付渠道，默认 alipay */
    private String channel = "alipay";
}