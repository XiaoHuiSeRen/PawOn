package com.pawon.rescuestation.controller;


import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.Result;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.rescuestation.domain.RescueApplication;
import com.pawon.rescuestation.domain.dto.RescueApplicationDto;
import com.pawon.rescuestation.domain.dto.StationQueryDto;
import com.pawon.rescuestation.domain.vo.RescueApplicationVo;
import com.pawon.rescuestation.domain.vo.StationCardDataVo;
import com.pawon.rescuestation.service.IRescueApplicationService;
import io.minio.errors.MinioException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 救助站申请表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@RestController
@RequestMapping("/rescue")
@Tag(name = "救助站申请相关操作")
public class RescueApplicationController {

    @Autowired
    private IRescueApplicationService rescueApplicationService;

    @Operation(summary = "创建救助站申请")
    @PostMapping("/create")
    public Result<String> createRescueApplication(
            @Parameter(description = "救助站信息")
            RescueApplicationDto dto
    ) throws MinioException, IOException {
        rescueApplicationService.create(dto);
        return Result.success("申请成功");
    }

    @Operation(summary = "加入救助站申请")
    @PostMapping("/join")
    public Result<String> joinRescueApplication(
            @Parameter(description = "救助站信息")
            RescueApplicationDto dto
    ) throws MinioException, IOException {
        rescueApplicationService.join(dto);
        return Result.success("申请成功");
    }

    @Operation(summary = "获取救助站申请列表")
    @GetMapping("/getShelterApplicationList")
    public Result<List<RescueApplication>> getShelterApplicationList(
            @Parameter(description = "查询参数") PageQuery page
    ) {
        return Result.success(rescueApplicationService.getShelterApplicationList(page));
    }

    @Operation(summary = "救助站管理顶部数据卡片")
    @GetMapping("/getShelterApplicationCardData")
    public Result<StationCardDataVo.StationApplicationManageCardDataVo> getShelterApplicationCardData() {
        return Result.success(rescueApplicationService.getShelterApplicationCardData());
    }

    @Operation(summary = "获取救助站申请列表(图表数据)")
    @GetMapping("/getShelterApplicationListForChart")
    public Result<List<RescueApplicationVo>> getShelterApplicationListForChart(
            @Parameter(description = "查询参数") StationQueryDto dto
    ) {
        return Result.success(rescueApplicationService.getShelterApplicationListForChart(dto));
    }

    @Operation(summary = "获取救助站申请详细数据")
    @GetMapping("/getShelterApplicationDetail/{id}")
    public Result<RescueApplication> getShelterApplicationDetail(
            @Parameter(description = "救助站申请ID")
            @PathVariable Integer id
    ) {
        return Result.success(rescueApplicationService.getShelterApplicationDetail(id));
    }

    @Operation(summary = "救助站申请审批")
    @PostMapping("/approve")
    public Result<String> approveRescueApplication(
            @Parameter(description = "审核请求类")
            @RequestBody ReviewResultDto dto
    ) {
        rescueApplicationService.approveRescueApplication(dto);
        return Result.success("审批成功");
    }


}
