package com.pawon.adoption.OfflineAdoption.domain.vo;

import lombok.Data;

@Data
public class AnimalOverviewDataCardVo {

    // 总动物数量
    private Long totalAnimals;

    // 可领养数量
    private Long totalAvailable;

    // 被领养数量
    private Long totalAdopted;

    // 领养审核中数量
    private Long totalAdopting;

}
