package com.pawon.adoption.OfflineAdoption.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 动物列表查询 DTO
 */
@Data
public class AnimalListQueryDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 页码 */
    private Integer page;

    /** 每页数量 */
    private Integer pageSize;

    /** 品种 */
    private String breed;

    /** 性别：male / female */
    private String gender;

    /** 年龄区间，如 "1-3" */
    private String age;

    /** 地区：省、市、区 */
    private List<String> region;
}