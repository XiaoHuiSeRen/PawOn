package com.pawon.rescuestation.domain.vo;

import com.pawon.rescuestation.domain.RescueApplication;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
public class RescueApplicationVo {

    private Long id;
    private String name;
    private String applicant;
    private String mode;
    private String city;
    private String status;
    private LocalDateTime createAt;

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class RescueApplicationDetailVo extends RescueApplication {
        private String applicantName;
    }


}
