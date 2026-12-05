package com.pawon.volunteer.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VolunteerUserInfoVo {
    private Long volunteerId;
    private String nickname;
    private Integer points;
    private Integer creditScore;
    private Integer completedTasks;
    private Integer serviceHours;
    private LocalDateTime createdAt;
}
