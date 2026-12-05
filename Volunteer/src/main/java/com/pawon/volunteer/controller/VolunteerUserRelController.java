package com.pawon.volunteer.controller;


import com.pawon.common.domain.Result;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.volunteer.domain.VolunteerApplication;
import com.pawon.volunteer.domain.dto.VolunteerFilterDto;
import com.pawon.volunteer.domain.vo.VolunteerApplicationCardVo;
import com.pawon.volunteer.domain.vo.VolunteerManagerCardVo;
import com.pawon.volunteer.domain.vo.VolunteerVo;
import com.pawon.volunteer.service.IVolunteerUserRelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 志愿者与用户关联表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-10-11
 */
@RestController
@RequestMapping("/volunteerUserRel")
@Tag(name = "志愿者-用户关联操作")
public class VolunteerUserRelController {

    @Autowired
    private IVolunteerUserRelService volunteerUserRelService;

    @Operation(summary = "获取志愿者管理页面顶部数据卡片")
    @GetMapping("/getVolunteerManagementData")
    public Result<VolunteerManagerCardVo> getVolunteerManagementData() {
        return Result.success(volunteerUserRelService.getVolunteerManagementData());
    }

    @Operation(summary = "获取在职志愿者列表")
    @GetMapping("/getVolunteerList")
    public Result<List<VolunteerVo>> getVolunteerList(
            @Parameter(description = "筛选参数") VolunteerFilterDto dto
    ) {
        return Result.success(volunteerUserRelService.getVolunteerList(dto));
    }

    @Operation(summary = "获取志愿者详情")
    @GetMapping("/getVolunteerDetail/{id}")
    public Result<VolunteerVo> getVolunteerDetail(
            @Parameter(description = "志愿者ID") @PathVariable Long id
    ) {
        return Result.success(volunteerUserRelService.getVolunteerDetail(id));
    }

    @Operation(summary = "调整志愿者状态")
    @PostMapping("/updateVolunteerStatus")
    public Result<String> updateVolunteerStatus(
            @Parameter(description = "申请审核统一请求体")
            @RequestBody ReviewResultDto dto
    ) {
        volunteerUserRelService.updateVolunteerStatus(dto);
        return Result.success();
    }
}
