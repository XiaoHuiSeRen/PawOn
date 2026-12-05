package com.pawon.volunteer.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VolunteerStaticCardVo {
    private Long totalTasksCount;
    private Long totalRecruitingTaskCount;
    private Long totalOngoingTaskCount;
    private Long totalDoneTaskCount;
}
