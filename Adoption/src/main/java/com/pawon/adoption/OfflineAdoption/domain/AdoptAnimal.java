package com.pawon.adoption.OfflineAdoption.domain;

import java.io.Serial;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 待领养动物表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("adopt_animal")
@Schema(description="待领养动物表")
public class AdoptAnimal implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属救助站 ID")
    @TableField("station_id")
    private Long stationId;

    @Schema(description = "名字")
    @TableField("name")
    private String name;

    @TableField("cover")
    @Schema(description = "封面图")
    private String cover;

    @Schema(description = "性别：male/female/unknown")
    @TableField("gender")
    private String gender;

    @Schema(description = "类型：cat/dog")
    @TableField("animal_type")
    private String animalType;

    @TableField("breed")
    @Schema(description = "品种")
    private String breed;

    @Schema(description = "年龄（岁）")
    @TableField("age")
    private Integer age;

    @Schema(description = "不足一岁时的月龄")
    @TableField("age_month")
    private Integer ageMonth;

    @Schema(description = "体重（kg）")
    @TableField("weight")
    private BigDecimal weight;

    @Schema(description = "毛色")
    @TableField("color")
    private String color;

    @Schema(description = "是否绝育：0否 1是")
    @TableField("is_sterilized")
    private Boolean isSterilized;

    @Schema(description = "是否已接种疫苗：0否 1是")
    @TableField("is_vaccinated")
    private Boolean isVaccinated;

    @Schema(description = "是否已驱虫：0否 1是")
    @TableField("is_dewormed")
    private Boolean isDewormed;

    @Schema(description = "健康状况：健康/亚健康/患病中")
    @TableField("health_status")
    private String healthStatus;

    @Schema(description = "残疾/特殊情况说明")
    @TableField("disability")
    private String disability;

    @Schema(description = "性格描述")
    @TableField("character_desc")
    private String characterDesc;

    @Schema(description = "救助故事")
    @TableField("rescue_story")
    private String rescueStory;

    @Schema(description = "领养要求")
    @TableField("adopt_require")
    private String adoptRequire;

    @Schema(description = "省")
    @TableField("province")
    private String province;

    @Schema(description = "市")
    @TableField("city")
    private String city;

    @Schema(description = "区")
    @TableField("district")
    private String district;

    @Schema(description = "状态：available待领养/reviewing审核中/adopted已领养/offline下架")
    @TableField("status")
    private String status;

    @Schema(description = "浏览量")
    @TableField("view_count")
    private Integer viewCount;

    @Schema(description = "发布时间")
    @TableField(value = "publish_time",fill = FieldFill.INSERT)
    private LocalDateTime publishTime = LocalDateTime.now();

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
