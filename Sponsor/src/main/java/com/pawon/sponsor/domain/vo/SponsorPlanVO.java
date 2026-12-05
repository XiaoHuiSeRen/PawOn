package com.pawon.sponsor.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 助养计划
 */
@Data
@Schema(description = "助养计划")
public class SponsorPlanVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String value;

    private String icon;

    private String label;

    private BigDecimal amount;

    private String unit;

    private String desc;

    private List<String> items;
}