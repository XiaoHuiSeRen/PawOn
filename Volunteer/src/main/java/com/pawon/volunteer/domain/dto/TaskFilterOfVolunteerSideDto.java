package com.pawon.volunteer.domain.dto;

import com.pawon.common.domain.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class TaskFilterOfVolunteerSideDto extends PageQuery {
    private String taskName;
    private String taskType;
}
