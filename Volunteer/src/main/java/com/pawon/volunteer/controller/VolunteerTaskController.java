package com.pawon.volunteer.controller;


import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.Exception.UpdateOperationException;
import com.pawon.common.Exception.VerifySignOutCodeException;
import com.pawon.common.domain.Result;
import com.pawon.volunteer.domain.VolunteerTask;
import com.pawon.volunteer.domain.dto.*;
import com.pawon.volunteer.domain.vo.TaskVo;
import com.pawon.volunteer.domain.vo.VolunteerStaticCardVo;
import com.pawon.volunteer.domain.vo.VolunteerUserInfoVo;
import com.pawon.volunteer.domain.vo.VolunteerVo;
import com.pawon.volunteer.service.IVolunteerTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.simpleframework.xml.Path;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 志愿者委托任务表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-10-22
 */
@RestController
@RequestMapping("/volunteerTask")
@Tag(name = "志愿者委托任务操作接口")
public class VolunteerTaskController {

    @Autowired
    private IVolunteerTaskService volunteerTaskService;

    @Operation(summary = "志愿者委托任务数据统计卡片")
    @GetMapping("/statCard")
    public Result<VolunteerStaticCardVo> statCard(
            @Parameter(description = "当来源为救助站时 为救助站id")
            @RequestParam(required = false) Long stationId
    ) {
        return Result.success(volunteerTaskService.statCard(stationId));
    }

    @Operation(summary = "新增委托")
    @PostMapping("/add")
    public Result<String> addTask(
            @Parameter(description = "新增参数对象") @RequestBody VolunteerTask task
    ) {
        volunteerTaskService.addTask(task);
        return Result.success();
    }

    @Operation(summary = "志愿者委托任务列表")
    @GetMapping("/list")
    public Result<List<TaskVo>> getTaskList(
            @Parameter(description = "查询参数") TaskFilterDto dto
    ) {
        return Result.success(volunteerTaskService.getTaskList(dto));
    }

    @Operation(summary = "志愿者委托任务详情")
    @GetMapping("/detail/{id}")
    public Result<VolunteerTask> getTaskDetail(
            @Parameter(description = "任务ID") @PathVariable Long id
    ) throws QueryOperationException {
        return Result.success(volunteerTaskService.getTaskDetail(id));
    }

    @Operation(summary = "编辑志愿者委托任务")
    @PostMapping("/edit")
    public Result<String> editTask(
            @Parameter(description = "修改参数对象") @RequestBody TaskVo task
    ) {
        volunteerTaskService.editTask(task);
        return Result.success();
    }

    // 志愿者端接口
    @Operation(summary = "获取用户信息")
    @GetMapping("/user/info")
    public Result<VolunteerUserInfoVo> getUserInfo() {
        return Result.success(volunteerTaskService.getUserInfo());
    }

    @Operation(summary = "获取任务列表")
    @GetMapping("/task/list")
    public Result<List<TaskVo>> getUserTaskList(
            @Parameter(description = "查询参数") TaskFilterOfVolunteerSideDto dto
    ) {
        return Result.success(volunteerTaskService.getUserTaskList(dto));
    }

    @Operation(summary = "获取任务详情")
    @GetMapping("/task/detail/{id}")
    public Result<TaskVo> getTaskDetailForVolunteer(
            @Parameter(description = "任务ID") @PathVariable Long id
    ) throws QueryOperationException {
        return Result.success(volunteerTaskService.getTaskDetailForVolunteer(id));
    }

    @Operation(summary = "接取委托")
    @PostMapping("/task/take")
    public Result<String> takeTask(
            @Parameter(description = "接取参数对象")
            @RequestBody TakeTaskDto dto
    ) throws UpdateOperationException, QueryOperationException {
        volunteerTaskService.takeTask(dto);
        return Result.success();
    }

    @Operation(summary = "取消接取")
    @PostMapping("/task/cancel")
    public Result<String> cancelTakeTask(
            @Parameter(description = "任务ID")
            @RequestBody CancelTaskDto dto
    ) throws UpdateOperationException, QueryOperationException {
        volunteerTaskService.cancelTakeTask(dto);
        return Result.success();
    }

    @Operation(summary = "获取已接取的委托列表")
    @GetMapping("/task/taken/list")
    public Result<List<TaskVo>> getTakenTaskList() throws QueryOperationException {
        return Result.success(volunteerTaskService.getTakenTaskList());
    }

    @Operation(summary = "到达打卡")
    @PostMapping("/task/arrive")
    public Result<String> arriveTask(
            @Parameter(description = "任务ID") @RequestBody ArriveDto dto
    ) throws QueryOperationException {
        volunteerTaskService.arriveTask(dto.getId());
        return Result.success();
    }

    @Operation(summary = "生成签退码")
    @GetMapping("/task/signOut/{id}")
    public Result<String> generateSignOutCode(
            @Parameter(description = "任务ID") @PathVariable Long id
    ) {
        return Result.success(volunteerTaskService.generateSignOutCode(id));
    }

    @Operation(summary = "校验签退码")
    @PostMapping("/task/verifySignOut")
    public Result<String> verifySignOutCode(
            @Parameter(description = "校验参数") @RequestBody VerifySignOutDto dto
    ) throws VerifySignOutCodeException, QueryOperationException {
        volunteerTaskService.verifySignOutCode(dto);
        return Result.success();
    }

}
