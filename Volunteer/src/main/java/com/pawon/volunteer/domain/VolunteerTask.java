package com.pawon.volunteer.domain;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serial;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 志愿者委托任务表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("volunteer_task")
@Schema(description = "志愿者委托任务表")
public class VolunteerTask implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "发布方类型：platform平台 / station救助站")
    @TableField("publisher_type")
    private String publisherType;

    @Schema(description = "发布方 ID（如果是救助站发布，存救助站 ID；平台发布可为空）")
    @TableField("publisher_id")
    private Long publisherId;

    @Schema(description = "委托标题")
    @TableField("title")
    private String title;

    @Schema(description = "任务类型：日常照料/宣传推广/拍摄记录/活动策划/运输接送/技术支持/领养回访/物资募集")
    @TableField("type")
    private String type;

    @Schema(description = "任务详细描述")
    @TableField("description")
    private String description;

    @Schema(description = "奖励积分")
    @TableField("reward")
    private Integer reward;

    @Schema(description = "需求人数")
    @TableField("need_count")
    private Integer needCount;

    @Schema(description = "当前已接单/报名人数")
    @TableField("applicant_count")
    private Integer applicantCount;

    @Schema(description = "截止时间/任务执行时间")
    @TableField("deadline")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime deadline;

    @Schema(description = "委托地点")
    @TableField("location")
    private String location;

    @Schema(description = "状态：recruiting招募中/ongoing进行中/done已完成/canceled已取消")
    @TableField("status")
    private String status;

    @Schema(description = "发布时间")
    @TableField(value = "created_at")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @TableField(value = "updated_at")
    private LocalDateTime updatedAt;


}
