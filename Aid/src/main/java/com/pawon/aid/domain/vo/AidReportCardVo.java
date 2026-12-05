package com.pawon.aid.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class AidReportCardVo {

    private Long totalAids;

    // 0
    private Long pendingAids;

    // 2
    private Long rescuingAids;

    // 3
    private Long completedAids;

}
