package com.pawon.adoption.OfflineAdoption.domain.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
public class AdoptionApplicationsVo {

    // 申请ID
    private Long id;

    // 申请人昵称
    private String applicant;

    // 动物名称
    private String animalName;

    // 动物类型
    private String animalType;

    // 申请日期
    private LocalDateTime applicationDate;

    // 申请状态
    private String status;

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class AdoptionApplicationsForManagerVo extends AdoptionApplicationsVo {
        // 动物id
        private Long animalId;

        // 所属救助站id
        private Long stationId;

        // 所属救助站名称
        private String stationName;

        // 申请人电话
        private String applicantPhone;
    }

}
