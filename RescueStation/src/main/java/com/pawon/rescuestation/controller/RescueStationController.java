package com.pawon.rescuestation.controller;


import com.pawon.common.Exception.UpdateOperationException;
import com.pawon.common.domain.Result;
import com.pawon.rescuestation.domain.RescueStation;
import com.pawon.rescuestation.domain.dto.StationQueryDto;
import com.pawon.rescuestation.domain.vo.*;
import com.pawon.rescuestation.service.IRescueStationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 已合作救助站表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@RestController
@RequestMapping("/station")
@Tag(name = "救助站管理")
public class RescueStationController {

    @Autowired
    private IRescueStationService rescueStationService;

    @Operation(summary = "获取所有救助站名称")
    @GetMapping("/all")
    public Result<List<RescueStationVo>> getAllRescueStations() {
        return Result.success(rescueStationService.getAllRescueStations());
    }

    @Operation(summary = "获取所有救助站名称")
    @GetMapping("/getTarget")
    public Result<RescueStationVo> getTarget() {
        return Result.success(rescueStationService.getTarget());
    }

    @Operation(summary = "获取已合作救助站数量")
    @GetMapping("/getStationCount")
    public Result<Long> getAllRescueStationsCount() {
        return Result.success(rescueStationService.count());
    }

    @Operation(summary = "统计每个救助站各有动物数量")
    @GetMapping("/getStationAnimalCount")
    public Result<List<StationAnimalCountVo>> getStationAnimalCount() {
        return Result.success(rescueStationService.getStationAnimalCount());
    }

    @Operation(summary = "救助站管理数据卡片")
    @GetMapping("/getStationCardData")
    public Result<StationCardDataVo> getStationCardData() {
        return Result.success(rescueStationService.getStationCardData());
    }

    @Operation(summary = "获取救助站列表")
    @GetMapping("/getStationData")
    public Result<List<RescueStationListVo>> getStationData(
            @Parameter(description = "查询参数") StationQueryDto dto
    ) {
        return Result.success(rescueStationService.getStationData(dto));
    }

    @Operation(summary = "获取救助站详情")
    @GetMapping("/getStationDetail/{id}")
    public Result<StationDetailVo> getStationDetail(
            @Parameter(description = "救助站ID")
            @PathVariable Long id
    ) {
        return Result.success(rescueStationService.getStationDetail(id));
    }

    @Operation(summary = "更新救助站信息")
    @PostMapping("/updateStation")
    public Result<String> updateStation(
            @Parameter(description = "救助站信息")
            @RequestBody StationDetailVo station
    ) throws UpdateOperationException {
        rescueStationService.updateStation(station);
        return Result.success();
    }

}
