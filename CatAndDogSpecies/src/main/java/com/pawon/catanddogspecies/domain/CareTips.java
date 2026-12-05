package com.pawon.catanddogspecies.domain;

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
 * 饲养建议表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("care_tips")
@Schema(description="饲养建议表")
public class CareTips implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "建议ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "品种ID")
    @TableField("breed_id")
    private Integer breedId;

    @Schema(description = "建议内容")
    @TableField("tip_content")
    private String tipContent;

    @TableField("tip_order")
    @Schema(description = "排序")
    private Integer tipOrder;

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt;


}
