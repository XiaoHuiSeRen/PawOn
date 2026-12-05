package com.pawon.sponsor.controller;


import com.pawon.common.domain.Result;
import com.pawon.sponsor.domain.vo.SponsorPlanVO;
import com.pawon.sponsor.service.ISponsorPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 助养方案表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@RestController
@RequestMapping("/sponsor")
@Tag(name = "助养操作接口")
public class SponsorPlanController {

    @Autowired
    private ISponsorPlanService sponsorPlanService;

    @Operation(summary = "获取助养方案")
    @GetMapping("/getPlanList")
    public Result<List<SponsorPlanVO>> getSponsorPlanList() {
        return Result.success(sponsorPlanService.getSponsorPlanList());
    }




}
