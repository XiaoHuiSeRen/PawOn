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
 * 志愿者与用户关联表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("volunteer_user_rel")
@Schema(description = "志愿者与用户关联表")
public class VolunteerUserRel implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "平台用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "志愿者 ID（volunteer_application.id）")
    @TableField("volunteer_id")
    private Long volunteerId;

    @Schema(description = "状态：active正常/disabled停用")
    @TableField("status")
    private String status;

    @Schema(description = "加入时间")
    @TableField(value = "joined_at",fill = FieldFill.INSERT)
    private LocalDateTime joinedAt = LocalDateTime.now();

    @Schema(description  = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
