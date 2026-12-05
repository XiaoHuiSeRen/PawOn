package com.pawon.aid.controller;

import com.pawon.aid.domain.AnimalReport;
import com.pawon.aid.domain.dto.AnimalReportForm;
import com.pawon.aid.domain.dto.AssignDto;
import com.pawon.aid.domain.dto.ReportListQueryDto;
import com.pawon.aid.domain.vo.AidReportCardVo;
import com.pawon.aid.domain.vo.ReportRecordDetailVo;
import com.pawon.aid.service.IAnimalReportService;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.Result;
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
 * 流浪动物求助报告表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-12
 */
@RestController
@RequestMapping("/report")
@Tag(name = "援助操作")
public class AnimalReportController {

    @Autowired
    private IAnimalReportService animalReportService;

    @Operation(summary = "提交援助报告")
    @PostMapping("/submit")
    public Result<String> submitReport(
            @Parameter(description = "报告信息") AnimalReportForm form
    ) throws MinioException, IOException {
        animalReportService.submitReport(form);
        return Result.success("提交成功");
    }

    @Operation(summary = "获取用户提交的援助报告列表")
    @GetMapping("/getMyReports")
    public Result<List<AnimalReport>> getMyReports(
            @Parameter(description = "分页参数") PageQuery page
    ) {
        return Result.success("获取成功", animalReportService.getMyReports(page));
    }

    @Operation(summary = "获取救助报告统计数据")
    @GetMapping("/getStatistics")
    public Result<AidReportCardVo> getStatistics() {
        return Result.success("获取成功", animalReportService.getStatistics());
    }

    @Operation(summary = "获取救助报告列表")
    @GetMapping("/getList")
    public Result<List<AnimalReport>> getList(
            @Parameter(description = "查询参数") ReportListQueryDto dto
    ) {
        return Result.success("获取成功", animalReportService.getList(dto));
    }

    @Operation(summary = "获取救助报告详情")
    @GetMapping("/getDetail/{id}")
    public Result<ReportRecordDetailVo> getDetail(
            @Parameter(description = "报告ID") @PathVariable Long id
    ) throws QueryOperationException {
        return Result.success("获取成功", animalReportService.getDetail(id));
    }

    @Operation(summary = "分配援助报告至救助站")
    @PostMapping("/assign")
    public Result<String> assignReport(
            @Parameter(description = "分配参数")
            @RequestBody AssignDto assignDto
            ) {
        animalReportService.assignReport(assignDto);
        return Result.success("分配成功");
    }

}
