package com.pawon.rescuestation.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serial;
import java.io.Serializable;

/**
 * 救助站入驻申请 DTO
 */
@Data
@Schema(description = "救助站入驻申请")
public class RescueApplicationDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String mode;

    private String name;

    private String contactName;

    private String phone;

    private String wechat;

    private String city;

    private String address;

    private Integer foundYear;

    private Integer animalCount;

    private String venueType;

    private String intro;

    private Boolean agreeTerm;

    private MultipartFile[] qualificationFiles;
}