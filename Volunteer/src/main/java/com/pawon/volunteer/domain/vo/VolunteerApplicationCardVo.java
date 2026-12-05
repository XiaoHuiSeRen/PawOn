package com.pawon.volunteer.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VolunteerApplicationCardVo {
    private Long totalApplicationsCount;
    private Long pendingApplicationsCount;
    private Long passedApplicationsCount;
    private Long rejectedApplicationsCount;
}
