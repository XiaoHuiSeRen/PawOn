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
 * 救助站申请资质图片表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rescue_application_photo")
@Schema(description="救助站申请资质图片表")
public class RescueApplicationPhoto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联 rescue_application.id")
    @TableField("application_id")
    private Long applicationId;

    @Schema(description = "图片地址")
    @TableField("url")
    private String url;

    @Schema(description = "原始文件名")
    @TableField("file_name")
    private String fileName;

    @Schema(description = "MIME 类型")
    @TableField("mime_type")
    private String mimeType;

    @Schema(description = "排序")
    @TableField("sort")
    private Integer sort;

    @Schema(description  = "上传时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();


}
