package com.pawon.aid.domain.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Data
public class AnimalReportForm {
    private String location;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime foundTime;

    private String stillThere;
    private String animalType;
    private String injured;
    private String condition;
    private String name;
    private String phone;
    private String wechat;
    private String canHelp;
    private String remark;
    private Boolean agree;
    private MultipartFile[] photos;
}
