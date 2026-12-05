package com.pawon.aid.domain.vo;

import com.pawon.aid.domain.AnimalReport;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ReportRecordDetailVo extends AnimalReport {

    // 救助站名称
    private String stationName;

    // 救助站联系方式
    private String stationContact;
}
