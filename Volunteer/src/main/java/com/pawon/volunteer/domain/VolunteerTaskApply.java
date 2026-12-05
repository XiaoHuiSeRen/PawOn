package com.pawon.volunteer.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serial;
import java.time.LocalDateTime;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 志愿者接单记录表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("volunteer_task_apply")
@Schema(description = "志愿者接单记录表")
public class VolunteerTaskApply implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "委托任务 ID")
    @TableField(value = "task_id")
    private Long taskId;

    @Schema(description = "接单志愿者 ID")
    @TableField(value = "volunteer_id")
    private Long volunteerId;

    @Schema(description = "状态：ongoing进行中/completed已完成/canceled已取消/penalized违规")
    @TableField(value = "status")
    private String status;

    @Schema(description = "接单时间")
    @TableField(value = "apply_time")
    private LocalDateTime applyTime;

    @Schema(description = "完成时间")
    @TableField(value = "finish_time")
    private LocalDateTime finishTime;

    @Schema(description = "完成凭证图片（逗号分隔的 URL）")
    @TableField(value = "proof_images")
    private String proofImages;

    @Schema(description = "打卡备注/取消理由")
    @TableField(value = "remark")
    private String remark;


}
