package com.pawon.rescuestation.domain;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 救助站申请表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rescue_application")
@Schema(description = "救助站申请表")
public class RescueApplication implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "申请人用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "模式：create成立/join入驻")
    @TableField("mode")
    private String mode;

    @Schema(description = "救助站名称")
    @TableField("name")
    private String name;

    @Schema(description = "联系人")
    @TableField("contact_name")
    private String contactName;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "微信号")
    @TableField("wechat")
    private String wechat;

    @Schema(description = "所在城市")
    @TableField("city")
    private String city;

    @Schema(description = "详细地址")
    @TableField("address")
    private String address;

    @Schema(description = "成立年份")
    @TableField("found_year")
    private Integer foundYear;

    @Schema(description = "现有动物数")
    @TableField("animal_count")
    private Integer animalCount;

    @Schema(description = "收容场所：自有场所/租赁场所/合作寄养点")
    @TableField("venue_type")
    private String venueType;

    @Schema(description = "救助站简介")
    @TableField("intro")
    private String intro;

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
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
