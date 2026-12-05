package com.pawon.adoption.OfflineAdoption.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 动物列表项 VO
 */
@Data
public class AnimalListItemVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 名字 */
    private String name;

    /** 封面图 URL */
    private String cover;

    /** 性别：male / female / unknown */
    private String gender;

    /** 类型：cat / dog / other */
    private String animalType;

    /** 年龄（岁），0 表示不足一岁 */
    private Integer age;

    /** 月龄，age 为 0 时使用 */
    private Integer ageMonth;

    /** 所在城市 */
    private String city;

    /** 所在区域 */
    private String district;

    /** 所在省份 */
    private String province;

    /** 标签 */
    private List<String> tags;
}