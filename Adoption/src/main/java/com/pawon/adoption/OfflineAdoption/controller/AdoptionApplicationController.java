package com.pawon.adoption.OfflineAdoption.controller;


import com.pawon.adoption.OfflineAdoption.domain.AdoptionApplication;
import com.pawon.adoption.OfflineAdoption.domain.dto.AdoptionApplicationFormDto;
import com.pawon.adoption.OfflineAdoption.domain.dto.AdoptionApplicationQueryDto;
import com.pawon.adoption.OfflineAdoption.domain.vo.AdoptionApplicationCardVo;
import com.pawon.adoption.OfflineAdoption.domain.vo.AdoptionApplicationsVo;
import com.pawon.adoption.OfflineAdoption.service.IAdoptionApplicationService;
import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.Result;
import com.pawon.common.domain.ReviewResultDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 领养申请表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-17
 */
@RestController
@RequestMapping("/adoptionApplication")
@Tag(name = "领养申请操作")
public class AdoptionApplicationController {

    @Autowired
    private IAdoptionApplicationService adoptionApplicationService;

    @Operation(summary = "提交领养申请")
    @PostMapping("/submit")
    public Result<String> submitAdoptionApplication(
            @Parameter(description = "领养申请信息")
            @RequestBody AdoptionApplicationFormDto form
    ) {
        adoptionApplicationService.submitAdoptionApplication(form);
        return Result.success("提交成功");
    }

    @Operation(summary = "获取领养申请信息")
    @GetMapping("/getAdoptionApplications")
    public Result<List<AdoptionApplication>> getAdoptionApplications(
            @Parameter(description = "分页参数") PageQuery page
    ) {
        return Result.success(adoptionApplicationService.getAdoptionApplications(page));
    }

    @Operation(summary = "获取领养申请列表")
    @GetMapping("/getAdoptionApplicationList")
    public Result<List<AdoptionApplicationsVo>> getAdoptionApplicationList(
            @Parameter(description = "当来源为救助站时 传入救助站ID") @RequestParam(required = false) Long id
    ) {
        return Result.success(adoptionApplicationService.getAdoptionApplicationList(id));
    }

    @Operation(summary = "获取领养申请统计信息数据卡片")
    @GetMapping("/getAdoptionApplicationCard")
    public Result<AdoptionApplicationCardVo> getAdoptionApplicationCard(
            @Parameter(description = "当来源为救助站时 传入救助站ID") @RequestParam(required = false) Long id
    ) {
        return Result.success(adoptionApplicationService.getAdoptionApplicationCard(id));
    }

    @Operation(summary = "获取领养申请列表")
    @GetMapping("/getAdoptionApplicationListForManager")
    public Result<List<AdoptionApplicationsVo.AdoptionApplicationsForManagerVo>> getAdoptionApplicationList(
            @Parameter(description = "领养申请查询参数") AdoptionApplicationQueryDto queryDto
    ) {
        return Result.success(adoptionApplicationService.getAdoptionApplicationListByQueryDto(queryDto));
    }

    @Operation(summary = "获取领养申请详情")
    @GetMapping("/getAdoptionApplicationDetail/{id}")
    public Result<AdoptionApplicationsVo.AdoptionApplicationsForManagerVo> getAdoptionApplicationDetail(
            @Parameter(description = "领养申请ID") @PathVariable Long id
    ) {
        return Result.success(adoptionApplicationService.getAdoptionApplicationDetail(id));
    }

    @Operation(summary = "领养申请审批")
    @PostMapping("/approve")
    public Result<String> approveAdoptionApplication(
            @Parameter(description = "审核请求类")
            @RequestBody ReviewResultDto dto
            ) {
        adoptionApplicationService.approveAdoptionApplication(dto);
        return Result.success("审批成功");
    }
}
