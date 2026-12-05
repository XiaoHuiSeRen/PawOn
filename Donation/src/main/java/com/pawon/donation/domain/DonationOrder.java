package com.pawon.donation.domain;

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
 * 捐赠订单表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("donation_order")
@Schema(description="捐赠订单表")
public class DonationOrder implements Serializable {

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

    @Schema(description = "捐赠用途")
    @TableField("purpose")
    private String purpose;

    @Schema(description = "金额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "指定救助站")
    @TableField("station_id")
    private Long stationId;

    @Schema(description = "捐赠人称呼")
    @TableField("donor_name")
    private String donorName;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "邮箱")
    @TableField("email")
    private String email;

    @Schema(description = "是否匿名")
    @TableField("anonymous")
    private Boolean anonymous;

    @Schema(description = "支付状态")
    @TableField("payment_status")
    private String paymentStatus;

    @Schema(description = "支付时间")
    @TableField(value = "paid_at",fill = FieldFill.INSERT)
    private LocalDateTime paidAt = LocalDateTime.now();

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
