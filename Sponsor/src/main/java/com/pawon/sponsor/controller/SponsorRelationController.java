package com.pawon.sponsor.controller;


import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.Result;
import com.pawon.sponsor.domain.SponsorRelation;
import com.pawon.sponsor.service.ISponsorRelationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 助养关系表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@RestController
@RequestMapping("/sponsorRelation")
public class SponsorRelationController {

    @Autowired
    private ISponsorRelationService sponsorRelationService;

    @Operation(summary = "获取 我的助养 列表")
    @GetMapping("/list")
    public Result<List<SponsorRelation>> getList(
            @Parameter(description = "分页参数") PageQuery pageQuery
    ) {
        return Result.success(sponsorRelationService.getList(pageQuery));
    }

}
