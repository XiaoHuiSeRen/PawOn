package com.pawon.adoption.OfflineAdoption.domain.vo;

import lombok.Data;

@Data
public class AdoptionApplicationCardVo {

    private Long totalAdoptionApplicationCount;

    private Long pendingAdoptionApplicationCount;

    private Long adoptedAdoptionApplicationCount;

    private Long rejectedAdoptionApplicationCount;
}
