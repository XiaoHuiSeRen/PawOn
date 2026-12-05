package com.pawon.pay.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 支付结果 VO
 */
@Data
public class PayResultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 商户订单号 */
    private String outTradeNo;

    /** 二维码 base64 图片 */
    private String qrCodeUrl;

    /** 支付状态 */
    private String status;
}