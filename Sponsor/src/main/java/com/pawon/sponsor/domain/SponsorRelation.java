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
 * 助养关系表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sponsor_relation")
@Schema(description = "助养关系表")
public class SponsorRelation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "助养人用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "被助养动物 ID")
    @TableField("animal_id")
    private Long animalId;

    @Schema(description = "所属救助站 ID")
    @TableField("station_id")
    private Long stationId;

    @Schema(description = "来源申请 ID")
    @TableField("application_id")
    private Long applicationId;

    @Schema(description = "助养方案：basic/standard/premium")
    @TableField("plan")
    private String plan;

    @Schema(description = "每月助养金额（元）")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "状态：active助养中/paused暂停/ended已结束")
    @TableField("status")
    private String status;

    @Schema(description = "开始助养时间")
    @TableField("started_at")
    private LocalDateTime startedAt;

    @Schema(description = "结束助养时间")
    @TableField("ended_at")
    private LocalDateTime endedAt;

    @Schema(description = "创建时间")
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
