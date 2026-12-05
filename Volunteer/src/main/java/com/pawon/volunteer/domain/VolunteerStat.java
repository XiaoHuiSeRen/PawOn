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
 * 志愿者数据统计表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("volunteer_stat")
@Schema(description = "志愿者数据统计表")
public class VolunteerStat implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "志愿者 ID")
    @TableField("volunteer_id")
    private Long volunteerId;

    @Schema(description = "当前可用积分")
    @TableField("points")
    private Integer points;

    @Schema(description = "信用分，默认100，低于60分冻结接单")
    @TableField("credit_score")
    private Integer creditScore;

    @Schema(description = "累计完成委托次数")
    @TableField("completed_tasks")
    private Integer completedTasks;

    @Schema(description = "累计服务时长（小时）")
    @TableField("service_hours")
    private Integer serviceHours;

    @Schema(description = "创建时间")
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
