package com.pawon.volunteer.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VolunteerManagerCardVo {
    private Long totalVolunteersCount;
    private Long totalActiveCount;
    private Long totalDisableCount;
    private Integer totalServiceHours;
}
