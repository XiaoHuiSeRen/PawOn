package com.pawon.aid.domain;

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
 * 流浪动物求助报告表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("animal_report")
@Schema(description="流浪动物求助报告表")
public class AnimalReport implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "发现地点")
    @TableField("location")
    private String location;

    @Schema(description = "发现时间")
    @TableField("found_time")
    private LocalDateTime foundTime;

    @Schema(description = "是否仍在原地：yes/no/unsure")
    @TableField("still_there")
    private String stillThere;

    @Schema(description = "动物类型：cat/dog/other")
    @TableField("animal_type")
    private String animalType;

    @Schema(description = "是否受伤：yes/no/unsure")
    @TableField("injured")
    private String injured;

    @Schema(description = "伤情/身体状况描述")
    @TableField("condition_desc")
    private String conditionDesc;

    @Schema(description = "报告人称呼")
    @TableField("reporter_name")
    private String reporterName;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "微信号（选填）")
    @TableField("wechat")
    private String wechat;

    @Schema(description = "是否愿意现场协助：yes/no/maybe")
    @TableField("can_help")
    private String canHelp;

    @Schema(description = "补充说明")
    @TableField("remark")
    private String remark;

    @Schema(description = "是否同意条款：0否 1是")
    @TableField("agree")
    private Boolean agree;

    @Schema(description = "状态：0待处理 1已对接 2救助中 3已完成 4已关闭")
    @TableField("status")
    private Integer status;

    @Schema(description = "受理的救助站的id")
    @TableField("station_id")
    private Long stationId;

    @Schema(description = "审核备注")
    @TableField("review_notes")
    private String reviewNotes;

    @Schema(description = "提交时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
