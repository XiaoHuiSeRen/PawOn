package com.pawon.rescuestation.domain;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 已合作救助站表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rescue_station")
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "已合作救助站表")
public class RescueStation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "负责人用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "来源申请 ID")
    @TableField("application_id")
    private Long applicationId;

    @Schema(description = "救助站名称")
    @TableField("name")
    private String name;

    @Schema(description = "联系人")
    @TableField("contact_name")
    private String contactName;

    @Schema(description = "联系电话")
    @TableField("")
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

    @Schema(description = "收容场所")
    @TableField("venue_type")
    private String venueType;

    @Schema(description = "救助站简介")
    @TableField("intro")
    private String intro;

    @Schema(description = "Logo 图片地址")
    @TableField("logo")
    private String logo;

    @Schema(description = "状态：active正常/disabled停用")
    @TableField("status")
    private String status;

    @Schema(description = "加入类型：自建 create/入驻 join")
    @TableField("type")
    private String type;

    @Schema(description = "入驻时间")
    @TableField("joined_at")
    private LocalDateTime joinedAt;

    @Schema(description = "创建时间")
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
