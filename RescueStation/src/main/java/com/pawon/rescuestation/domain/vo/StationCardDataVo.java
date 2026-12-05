package com.pawon.rescuestation.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StationCardDataVo {
    private Long stationCount;
    private Long activeCount;
    private Long disableCount;
    private Long animalCount;

    @Data
    public static class StationApplicationManageCardDataVo {
        private Long totalApplications;
        private Long pendingApplications;
        private Long passedApplications;
        private Long rejectedApplications;
    }
}
