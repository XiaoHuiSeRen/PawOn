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
 * 助养方案表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sponsor_plan")
@Schema(description = "助养方案表")
public class SponsorPlan implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "方案标识：basic/standard/premium")
    @TableField("value")
    private String value;

    @Schema(description = "图标 emoji")
    @TableField("icon")
    private String icon;

    @Schema(description = "方案名称")
    @TableField("label")
    private String label;

    @Schema(description = "金额（元）")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "单位：月/季/年")
    @TableField("unit")
    private String unit;

    @Schema(description = "方案简述")
    @TableField("`desc`")
    private String desc;

    @Schema(description = "包含项目，JSON 数组")
    @TableField("items")
    private String items;

    @Schema(description = "排序")
    @TableField("sort")
    private Integer sort;

    @Schema(description = "状态：0停用 1正常")
    @TableField("status")
    private Integer status;

    @Schema(description = "创建时间")
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
