package com.pawon.sponsor.controller;


import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.Result;
import com.pawon.sponsor.domain.SponsorApplication;
import com.pawon.sponsor.domain.dto.SponsorApplicationDto;
import com.pawon.sponsor.domain.dto.SponsorOrderDto;
import com.pawon.sponsor.domain.vo.SponsorApplicationVo;
import com.pawon.sponsor.service.ISponsorApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 助养申请表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@RestController
@RequestMapping("/sponsorApplication")
@Tag(name = "助养申请操作")
public class SponsorApplicationController {

    @Autowired
    private ISponsorApplicationService sponsorApplicationService;

    @Operation(summary = "提交助养申请")
    @PostMapping("/submit")
    public Result<String> submitSponsorApplication(
            @Parameter(description = "助养申请信息")
            @RequestBody SponsorApplicationDto dto
    ) {
        sponsorApplicationService.submitSponsorApplication(dto);
        return Result.success("申请提交成功");
    }

    @Operation(summary = "获取助养申请列表")
    @GetMapping("/getSponsorApplicationList")
    public Result<List<SponsorApplicationVo>> getSponsorApplicationList(
            @Parameter(description = "分页参数") PageQuery page
    ) {
        return Result.success(sponsorApplicationService.getSponsorApplicationList(page));
    }

    @Operation(summary = "创建助养订单")
    @PostMapping("/createOrder")
    public Result<String> createOrder(
            @Parameter(description = "助养申请信息")
            @RequestBody SponsorOrderDto dto
    ) {
        return Result.success("订单创建成功", sponsorApplicationService.createOrder(dto));
    }

}
