package com.pawon.adoption.OfflineAdoption.domain;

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
 * 领养申请表
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("adoption_application")
@Schema(description="领养申请表")
public class AdoptionApplication implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "动物 ID")
    @TableField("animal_id")
    private Long animalId;

    @Schema(description = "救助站 ID")
    @TableField("station_id")
    private Long stationId;

    @Schema(description = "申请人称呼")
    @TableField("applicant_name")
    private String applicantName;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "微信号")
    @TableField("wechat")
    private String wechat;

    @Schema(description = "年龄")
    @TableField("age")
    private Integer age;

    @Schema(description = "职业")
    @TableField("occupation")
    private String occupation;

    @Schema(description = "居住城市")
    @TableField("city")
    private String city;

    @Schema(description = "住房情况：自有/租房/合租")
    @TableField("housing")
    private String housing;

    @Schema(description = "是否有养宠经验：0否 1是")
    @TableField("has_pet_exp")
    private Boolean hasPetExp;

    @Schema(description = "家人是否同意：0否 1是")
    @TableField("family_agree")
    private Boolean familyAgree;

    @Schema(description = "房东是否同意（租房时）")
    @TableField("landlord_agree")
    private Boolean landlordAgree;

    @Schema(description = "领养理由")
    @TableField("reason")
    private String reason;

    @Schema(description = "状态：pending待审核/passed通过/rejected拒绝/canceled取消")
    @TableField("status")
    private String status;

    @Schema(description = "审核备注")
    @TableField("review_remark")
    private String reviewRemark;

    @Schema(description = "提交时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt = LocalDateTime.now();


}
