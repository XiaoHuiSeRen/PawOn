package com.pawon.sponsor.domain;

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
 * 助养订单表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sponsor_order")
@Schema(description = "助养订单表")
public class SponsorOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "来源助养申请 ID")
    @TableField("application_id")
    private Long applicationId;

    @Schema(description = "助养方案：basic/standard/premium")
    @TableField("plan")
    private String plan;

    @Schema(description = "助养动物 ID 列表，逗号分隔")
    @TableField("animal_ids")
    private String animalIds;

    @Schema(description = "金额（元）")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "支付渠道")
    @TableField("payment_channel")
    private String paymentChannel;

    @Schema(description = "支付状态：unpaid/paid/failed/refunded")
    @TableField("payment_status")
    private String paymentStatus;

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
