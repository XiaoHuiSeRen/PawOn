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
 * 助养申请表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sponsor_application")
@Schema(description = "助养申请表")
public class SponsorApplication implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "申请人用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "助养方案：basic/standard/premium")
    @TableField("plan")
    private String plan;

    @Schema(description = "助养动物 ID 列表，逗号分隔")
    @TableField("animal_ids")
    private String animalIds;

    @Schema(description = "申请人称呼")
    @TableField("applicant_name")
    private String applicantName;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "微信号")
    @TableField("wechat")
    private String wechat;

    @Schema(description = "留言")
    @TableField("message")
    private String message;

    @Schema(description = "合计金额（元）")
    @TableField("total_amount")

    private BigDecimal totalAmount;

    @Schema(description = "状态：pending待审核/passed通过/rejected拒绝/canceled取消")
    @TableField("status")
    private String status;

    @Schema(description = "审核备注")
    @TableField("review_remark")
    private String reviewRemark;

    @Schema(description = "提交时间")
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at", fill = FieldFill.INSERT)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
