package com.pawon.adoption.OfflineAdoption.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class TrendVo {

    // 时间段
    private String period;

    // X轴
    private List<String> xAxis;

    // 救助数量
    private List<Integer> rescued;

    // 领养数量
    private List<Integer> adopted;


}
