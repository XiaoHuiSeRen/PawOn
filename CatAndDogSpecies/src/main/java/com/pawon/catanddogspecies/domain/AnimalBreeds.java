package com.pawon.catanddogspecies.domain;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;
import java.io.Serializable;



/**
 * <p>
 * 动物品种表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("animal_breeds")
@Accessors(chain = true)
@Schema(description="动物品种表")
public class AnimalBreeds implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "品种ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "中文名称")
    @TableField("name")
    private String name;

    @Schema(description = "英文名称")
    @TableField("english_name")
    private String englishName;

    @Schema(description = "类型：cat-猫，dog-犬")
    @TableField("type")
    private String type;

    @Schema(description = "品种图片")
    @TableField("pic")
    private String pic;

    @Schema(description = "简短描述")
    @TableField("short_desc")
    private String shortDesc;

    @Schema(description = "详细介绍")
    @TableField("description")
    private String description;

    @Schema(description = "品种特点")
    @TableField("characteristics")
    private String characteristics;

    @Schema(description = "适合人群")
    @TableField("suitable_for")
    private String suitableFor;

    @Schema(description = "体型：小型/中型/大型")
    @TableField("size")
    private String size;

    @Schema(description = "平均寿命")
    @TableField("lifespan")
    private String lifespan;

    @Schema(description = "体重范围")
    @TableField("weight")
    private String weight;

    @Schema(description = "饲养难度：简单/中等/困难")
    @TableField("care_level")
    private String careLevel;

    @Schema(description = "状态：1-启用，0-禁用")
    @TableField("status")
    @TableLogic
    private Integer status;

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
