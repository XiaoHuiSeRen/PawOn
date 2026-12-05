package com.pawon.volunteer.domain.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 志愿者报名 DTO
 */
@Data
public class VolunteerApplicationDto implements Serializable {

    private String name;
    private String phone;
    private String wechat;
    private Integer age;
    private String city;
    private String occupation;
    private List<String> roles;
    private List<String> availableTime;
    private String intro;
}