package com.pawon.adoption.OfflineAdoption.domain.dto;

import lombok.Data;

@Data
public class AdoptionApplicationFormDto {

    private Long animalId;

    private Long stationId;

    private String applicantName;

    private String phone;

    private String wechat;

    private Integer age;

    private String occupation;

    private String city;

    private String housing;

    private Boolean hasPetExp;

    private Boolean familyAgree;

    private Boolean landlordAgree;

    private String reason;

    private String reviewRemark;

}
