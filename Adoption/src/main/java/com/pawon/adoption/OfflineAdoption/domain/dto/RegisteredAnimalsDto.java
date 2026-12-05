package com.pawon.adoption.OfflineAdoption.domain.dto;

import com.pawon.common.domain.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RegisteredAnimalsDto extends PageQuery {

    // 动物名称
    private String name = null;

    // 动物编号
    private Long id = 0L;

    // 动物类型
    private String animalType;

    // 种类
    private String breed;

    // 站点编号
    private Long stationId;

    // 状态
    private String status;



}
