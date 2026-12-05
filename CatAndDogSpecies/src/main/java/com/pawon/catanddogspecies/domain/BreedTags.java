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
 * 品种标签表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("breed_tags")
@Schema(description="品种标签表")
public class BreedTags implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "标签ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "品种ID")
    @TableField("breed_id")
    private Integer breedId;

    @Schema(description = "标签名称")
    @TableField("tag_name")
    private String tagName;

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt;


}
