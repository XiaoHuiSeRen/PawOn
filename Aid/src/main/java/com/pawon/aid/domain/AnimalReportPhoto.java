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
 * 求助报告图片表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("animal_report_photo")
@Schema(description="求助报告图片表")
public class AnimalReportPhoto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联 animal_report.id")
    @TableField(value = "report_id")
    private Long reportId;

    @Schema(description = "图片访问地址")
    @TableField(value = "url")
    private String url;

    @Schema(description = "原始文件名")
    @TableField(value = "file_name")
    private String fileName;

    @Schema(description = "文件大小（字节）")
    @TableField(value = "file_size")
    private Integer fileSize;

    @Schema(description = "MIME 类型，如 image/jpeg")
    @TableField(value = "mime_type")
    private String mimeType;

    @Schema(description = "排序，0 为第一张")
    @TableField(value = "sort")
    private Integer sort;

    @Schema(description = "上传时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();


}
