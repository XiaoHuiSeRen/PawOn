package com.pawon.volunteer.controller;


import com.pawon.common.domain.Result;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.volunteer.domain.VolunteerApplication;
import com.pawon.volunteer.domain.dto.VolunteerApplicationDto;
import com.pawon.volunteer.domain.dto.VolunteerApplicationListDto;
import com.pawon.volunteer.domain.vo.VolunteerApplicationCardVo;
import com.pawon.volunteer.service.IVolunteerApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 志愿者申请表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-19
 */
@RestController
@RequestMapping("/volunteer")
@Tag(name = "志愿者操作")
public class VolunteerApplicationController {

    @Autowired
    private IVolunteerApplicationService volunteerApplicationService;

    @Operation(summary = "志愿者申请")
    @PostMapping("/apply")
    public Result<String> apply(
            @Parameter(description = "志愿者申请信息")
            @RequestBody VolunteerApplicationDto dto
    ) {
        volunteerApplicationService.apply(dto);
        return Result.success("申请成功");
    }

    @Operation(summary = "获取志愿者申请审核页面顶部数据卡片")
    @GetMapping("/getApplyCardInfo")
    public Result<VolunteerApplicationCardVo> getApplyCardInfo() {
        return Result.success(volunteerApplicationService.getApplyCardInfo());
    }

    @Operation(summary = "获取志愿者申请信息")
    @GetMapping("/getApplyInfo")
    public Result<List<VolunteerApplication>> getApplyInfo(
            @Parameter(description = "志愿者申请信息") VolunteerApplicationListDto dto
    ) {
        return Result.success(volunteerApplicationService.getApplyInfo(dto));
    }

    @Operation(summary = "获取详细申请信息")
    @GetMapping("/getApplyInfo/{id}")
    public Result<VolunteerApplication> getApplyInfoById(
            @Parameter(description = "志愿者申请信息") @PathVariable Long id
    ) {
        return Result.success(volunteerApplicationService.getById(id));
    }

    @Operation(summary = "审批申请")
    @PostMapping("/approve")
    public Result<String> approve(
            @Parameter(description = "志愿者申请信息")
            @RequestBody ReviewResultDto dto
    ) {
        volunteerApplicationService.approve(dto);
        return Result.success("审批成功");
    }

}
