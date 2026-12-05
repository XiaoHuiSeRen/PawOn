package com.pawon.adoption.OfflineAdoption.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdoptionAnimalDetailVO {

    private Long id;

    private Long stationId;

    private String stationName;

    private String name;

    private String cover;

    private String gender;

    private String animalType;

    private String breed;

    private Integer age;

    private Integer ageMonth;

    private BigDecimal weight;

    private String color;

    private Boolean isSterilized;

    private Boolean isVaccinated;

    private Boolean isDewormed;

    private String healthStatus;

    private String disability;

    private String characterDesc;

    private String rescueStory;

    private String adoptRequire;

    private String province;

    private String city;

    private String district;

    private LocalDateTime publishTime;
}
