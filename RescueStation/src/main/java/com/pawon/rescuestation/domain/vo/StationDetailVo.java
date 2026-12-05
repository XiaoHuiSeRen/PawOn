package com.pawon.rescuestation.domain.vo;

import com.pawon.rescuestation.domain.RescueStation;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class StationDetailVo extends RescueStation {

    // 救助站负责人
    private String stationPersonResponsible;

    // 负责人邮箱
    private String stationPersonEmail;

    // 负责人电话
    private String stationPersonPhone;
}
