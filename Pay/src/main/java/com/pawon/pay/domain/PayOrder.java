package com.pawon.pay.domain;

import java.io.Serial;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 支付订单表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pay_order")
@Schema(description = "支付订单表")
public class PayOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "商户订单号")
    @TableField("out_trade_no")
    private String outTradeNo;

    @Schema(description = "金额（元）")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "商品标题")
    @TableField("subject")
    private String subject;

    @Schema(description = "支付渠道：alipay/wechat")
    @TableField("channel")
    private String channel;

    @Schema(description = "支付平台流水号")
    @TableField("trade_no")
    private String tradeNo;

    @Schema(description = "状态：unpaid/paid/failed/refunded")
    @TableField("status")
    private String status;

    @Schema(description = "二维码链接")
    @TableField("qr_code")
    private String qrCode;

    @Schema(description = "支付时间")
    @TableField("paid_at")
    private LocalDateTime paidAt;

    @Schema(description = "创建时间")
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
