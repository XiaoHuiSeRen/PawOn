package com.pawon.volunteer.domain;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serial;
import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 志愿者申请表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("volunteer_application")
@Schema(description = "志愿者申请表")
public class VolunteerApplication implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "称呼")
    @TableField("name")
    private String name;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "微信号")
    @TableField("wechat")
    private String wechat;

    @Schema(description = "年龄")
    @TableField("age")
    private Integer age;

    @Schema(description = "所在城市")
    @TableField("city")
    private String city;

    @Schema(description = "职业")
    @TableField("occupation")
    private String occupation;

    @Schema(description = "服务方向，逗号分隔")
    @TableField("roles")
    private String roles;

    @Schema(description = "可服务时间，逗号分隔")
    @TableField("available_time")
    private String availableTime;

    @Schema(description = "个人介绍")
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
