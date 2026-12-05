package com.pawon.sponsor.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 助养申请提交 DTO
 */
@Data
@Schema(description = "助养申请")
public class SponsorApplicationDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String plan;

    private List<Long> animalIds;

    private String name;

    private String phone;

    private String wechat;

    private String message;

    private Boolean agree;

    private BigDecimal totalAmount;
}