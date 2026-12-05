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
 * 救助站申请与用户关联表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rescue_application_user_rel")
@Schema(description="救助站申请与用户关联表")
public class RescueApplicationUserRel implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "申请 ID")
    @TableField("application_id")
    private Long applicationId;

    @Schema(description = "关系：applicant申请人/reviewer审核人")
    @TableField("relation")
    private String relation;

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();


}
