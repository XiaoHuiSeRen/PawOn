package com.pawon.volunteer.domain.vo;

import com.pawon.volunteer.domain.VolunteerApplication;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class VolunteerVo extends VolunteerApplication {
    private String volunteerStatus;
}
