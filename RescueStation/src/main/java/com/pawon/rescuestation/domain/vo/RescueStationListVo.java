package com.pawon.rescuestation.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RescueStationListVo {
    private Long id;
    private String name;
    private String contactName;
    private String phone;
    private String city;
    private Integer animalCount;
    private String status;
    private String type;
    private LocalDateTime joinedAt;
}
