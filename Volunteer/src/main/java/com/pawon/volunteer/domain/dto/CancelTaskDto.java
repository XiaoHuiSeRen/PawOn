package com.pawon.volunteer.domain.dto;

import lombok.Data;

@Data
public class CancelTaskDto {

    private Long taskId;
    private Long volunteerId;

}
