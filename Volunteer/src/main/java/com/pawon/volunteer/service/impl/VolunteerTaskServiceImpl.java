package com.pawon.volunteer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.authorization.service.ISysUserService;
import com.pawon.common.Constants.CommonConstants;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.Exception.UpdateOperationException;
import com.pawon.common.Exception.VerifySignOutCodeException;
import com.pawon.rescuestation.domain.RescueStation;
import com.pawon.rescuestation.service.IRescueStationService;
import com.pawon.volunteer.domain.VolunteerStat;
import com.pawon.volunteer.domain.VolunteerTask;
import com.pawon.volunteer.domain.VolunteerTaskApply;
import com.pawon.volunteer.domain.VolunteerUserRel;
import com.pawon.volunteer.domain.dto.*;
import com.pawon.volunteer.domain.vo.TaskVo;
import com.pawon.volunteer.domain.vo.VolunteerStaticCardVo;
import com.pawon.volunteer.domain.vo.VolunteerUserInfoVo;
import com.pawon.volunteer.mapper.VolunteerTaskMapper;
import com.pawon.volunteer.service.IVolunteerStatService;
import com.pawon.volunteer.service.IVolunteerTaskApplyService;
import com.pawon.volunteer.service.IVolunteerTaskService;
import com.pawon.volunteer.service.IVolunteerUserRelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 志愿者委托任务表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-10-22
 */
@Slf4j
@Service
public class VolunteerTaskServiceImpl extends ServiceImpl<VolunteerTaskMapper, VolunteerTask> implements IVolunteerTaskService {

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private IVolunteerUserRelService volunteerUserRelService;

    @Autowired
    private IVolunteerStatService volunteerStatService;

    @Autowired
    private IRescueStationService rescueStationService;

    @Autowired
    private IVolunteerTaskApplyService volunteerTaskApplyService;

    @Autowired
    private RedisTemplate<String, String> redis;

    @Override
    public VolunteerStaticCardVo statCard(Long stationId) {

        // 总委托数
        Long totalTasksCount = count(new LambdaQueryWrapper<VolunteerTask>()
                .eq(stationId != null, VolunteerTask::getPublisherId, stationId)
        );

        // 招募中的委托
        long recruiting = count(new LambdaQueryWrapper<VolunteerTask>()
                .eq(stationId != null, VolunteerTask::getPublisherId, stationId)
                .eq(VolunteerTask::getStatus, "recruiting")
        );

        // 进行中的委托
        long ongoing = count(new LambdaQueryWrapper<VolunteerTask>()
                .eq(stationId != null, VolunteerTask::getPublisherId, stationId)
                .eq(VolunteerTask::getStatus, "ongoing")
        );

        // 完成的委托
        long done = count(new LambdaQueryWrapper<VolunteerTask>()
                .eq(stationId != null, VolunteerTask::getPublisherId, stationId)
                .eq(VolunteerTask::getStatus, "done")
        );

        return new VolunteerStaticCardVo(totalTasksCount, recruiting, ongoing, done);
    }

    @Override
    public List<TaskVo> getTaskList(TaskFilterDto dto) {
        List<VolunteerTask> volunteerTasks = list(new LambdaQueryWrapper<VolunteerTask>()
                .like(StrUtil.isNotBlank(dto.getTitle()), VolunteerTask::getTitle, dto.getTitle())
                .eq(StrUtil.isNotBlank(dto.getType()), VolunteerTask::getType, dto.getType())
                .eq(StrUtil.isNotBlank(dto.getStatus()), VolunteerTask::getStatus, dto.getStatus())
                .eq(dto.getStationId() != null, VolunteerTask::getPublisherId, dto.getStationId())
                .ge(dto.getStartTime() != null, VolunteerTask::getCreatedAt, dto.getStartTime())
                .le(dto.getEndTime() != null, VolunteerTask::getCreatedAt, dto.getEndTime())
        );

        // 填充任务发布方名称
        return volunteerTasks.stream().map(task -> {
            TaskVo taskVo = new TaskVo();
            BeanUtil.copyProperties(task, taskVo);

            // id不为空 为救助站发布
            if (task.getPublisherId() != null) {
                RescueStation rescueStationServiceOne = rescueStationService.getOne(new LambdaQueryWrapper<RescueStation>()
                        .eq(RescueStation::getId, task.getPublisherId())
                );
                if (rescueStationServiceOne != null) taskVo.setPublisherName(rescueStationServiceOne.getName());
            }

            return taskVo;
        }).toList();
    }

    @Override
    public VolunteerTask getTaskDetail(Long id) throws QueryOperationException {
        VolunteerTask task = getOne(new LambdaQueryWrapper<VolunteerTask>().eq(VolunteerTask::getId, id));
        if (task == null) throw new QueryOperationException("任务不存在");

        TaskVo taskVo = new TaskVo();
        BeanUtil.copyProperties(task, taskVo);

        if (task.getPublisherId() != null)
            taskVo.setPublisherName(rescueStationService.getById(task.getPublisherId()).getName());
        return taskVo;
    }

    @Override
    public void editTask(TaskVo task) {
        update(new LambdaUpdateWrapper<VolunteerTask>()
                .eq(VolunteerTask::getId, task.getId()).set(VolunteerTask::getTitle, task.getTitle())
                .set(StrUtil.isNotBlank(task.getType()), VolunteerTask::getType, task.getType())
                .set(StrUtil.isNotBlank(task.getStatus()), VolunteerTask::getStatus, task.getStatus())
                .set(StrUtil.isNotBlank(task.getDescription()), VolunteerTask::getDescription, task.getDescription())
                .set(StrUtil.isNotBlank(task.getLocation()), VolunteerTask::getLocation, task.getLocation())
                .set(task.getDeadline() != null, VolunteerTask::getDeadline, task.getDeadline())
                .set(task.getReward() != null, VolunteerTask::getReward, task.getReward())
                .set(task.getNeedCount() != null, VolunteerTask::getNeedCount, task.getNeedCount())
                .set(task.getUpdatedAt() != null, VolunteerTask::getUpdatedAt, task.getUpdatedAt())
        );
    }

    @Override
    public void addTask(VolunteerTask task) {
        save(task);
    }

    @Override
    public VolunteerUserInfoVo getUserInfo() {
        long id = Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());

        VolunteerUserInfoVo vo = new VolunteerUserInfoVo();

        // 填充用户名称
        vo.setNickname(sysUserService.getById(id).getNickname());

        // 获取用户id对应的志愿者id
        VolunteerUserRel volunteerUserRel = volunteerUserRelService.getOne(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getUserId, id)
        );

        // 填充志愿者数据
        VolunteerStat volunteerStat = volunteerStatService.getOne(new LambdaQueryWrapper<VolunteerStat>()
                .eq(volunteerUserRel.getVolunteerId() != null, VolunteerStat::getVolunteerId, volunteerUserRel.getVolunteerId())
        );

        vo.setVolunteerId(volunteerStat.getVolunteerId());
        vo.setPoints(volunteerStat.getPoints());
        vo.setCreditScore(volunteerStat.getCreditScore());
        vo.setCompletedTasks(volunteerStat.getCompletedTasks());
        vo.setServiceHours(volunteerStat.getServiceHours());
        vo.setCreatedAt(volunteerStat.getCreatedAt());

        return vo;
    }

    @Override
    public List<TaskVo> getUserTaskList(TaskFilterOfVolunteerSideDto dto) {
        Page<VolunteerTask> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        List<VolunteerTask> volunteerTasks = list(page, new LambdaQueryWrapper<VolunteerTask>()
                .like(StrUtil.isNotBlank(dto.getTaskName()), VolunteerTask::getTitle, dto.getTaskName())
                .eq(StrUtil.isNotBlank(dto.getTaskType()), VolunteerTask::getType, dto.getTaskType())
        );

        // 填充任务发布方名称
        return volunteerTasks.stream().map(task -> {
            TaskVo taskVo = new TaskVo();
            BeanUtil.copyProperties(task, taskVo);

            // id不为空 为救助站发布
            if (task.getPublisherId() != null) {
                RescueStation rescueStationServiceOne = rescueStationService.getOne(new LambdaQueryWrapper<RescueStation>()
                        .eq(RescueStation::getId, task.getPublisherId())
                );
                if (rescueStationServiceOne != null) taskVo.setPublisherName(rescueStationServiceOne.getName());
            }

            return taskVo;
        }).toList();
    }

    @Override
    public TaskVo getTaskDetailForVolunteer(Long id) throws QueryOperationException {
        Long userId = Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());

        VolunteerTask task = getOne(new LambdaQueryWrapper<VolunteerTask>().eq(VolunteerTask::getId, id));
        if (task == null) throw new QueryOperationException("任务不存在");

        TaskVo taskVo = new TaskVo();
        BeanUtil.copyProperties(task, taskVo);

        if (task.getPublisherId() != null)
            taskVo.setPublisherName(rescueStationService.getById(task.getPublisherId()).getName());

        // 填充接取状态
        // 获取当前账户的志愿者id
        VolunteerUserRel volunteerUserRel = volunteerUserRelService.getOne(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getUserId, userId)
        );

        VolunteerTaskApply taskApplyServiceOne = volunteerTaskApplyService.getOne(new LambdaQueryWrapper<VolunteerTaskApply>()
                .eq(VolunteerTaskApply::getTaskId, task.getId())
                .eq(VolunteerTaskApply::getVolunteerId, volunteerUserRel.getVolunteerId())
                .in(VolunteerTaskApply::getStatus, "waiting", "ongoing")
        );

        taskVo.setApplyStatus(taskApplyServiceOne != null ? "accepted" : "not_accepted");
        taskVo.setTaskStatus(task.getStatus());

        return taskVo;
    }

    @Override
    public void takeTask(TakeTaskDto dto) throws UpdateOperationException, QueryOperationException {
        if (dto.getTaskId() == null || dto.getVolunteerId() == null)
            throw new QueryOperationException("任务ID或志愿者ID为空");

        VolunteerTask task = getOne(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getId, dto.getTaskId())
        );

        // 任务已开始
        if (LocalDateTime.now().isAfter(task.getDeadline()))
            throw new UpdateOperationException("任务已在进行中 不可报名");

        // 幂等性处理
        if (volunteerTaskApplyService.getOne(new LambdaQueryWrapper<VolunteerTaskApply>()
                .eq(VolunteerTaskApply::getTaskId, dto.getTaskId())
                .eq(VolunteerTaskApply::getVolunteerId, dto.getVolunteerId())
                .in(VolunteerTaskApply::getStatus, "waiting", "ongoing")
        ) != null)
            throw new UpdateOperationException("请勿重复接取任务");

        // 志愿者信誉分低于60，不允许接取任务
        VolunteerStat volunteerStat = volunteerStatService.getOne(new LambdaQueryWrapper<VolunteerStat>()
                .eq(VolunteerStat::getVolunteerId, dto.getVolunteerId())
        );
        if (volunteerStat.getCreditScore() < 60)
            throw new UpdateOperationException("志愿者信誉分低于60，不允许接取任务");

        // 接取任务记录
        VolunteerTaskApply apply = new VolunteerTaskApply();
        apply.setTaskId(dto.getTaskId());
        apply.setVolunteerId(dto.getVolunteerId());
        apply.setStatus("waiting");
        apply.setApplyTime(LocalDateTime.now());

        volunteerTaskApplyService.save(apply);

        // 更新人数 获取当前任务人数要求
        if (task.getApplicantCount() < task.getNeedCount()) {
            update(new LambdaUpdateWrapper<VolunteerTask>()
                    .eq(VolunteerTask::getId, dto.getTaskId())
                    .set(VolunteerTask::getApplicantCount, task.getApplicantCount() + 1)
            );
        }
    }

    @Override
    public void cancelTakeTask(CancelTaskDto dto) throws UpdateOperationException, QueryOperationException {
        VolunteerTaskApply taskApply = volunteerTaskApplyService.getOne(new LambdaQueryWrapper<VolunteerTaskApply>()
                .eq(VolunteerTaskApply::getTaskId, dto.getTaskId())
                .eq(VolunteerTaskApply::getVolunteerId, dto.getVolunteerId())
                .eq(VolunteerTaskApply::getStatus, "waiting")
        );

        if (taskApply == null) throw new QueryOperationException("无此接单记录");

        VolunteerTask task = getOne(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getId, dto.getTaskId())
        );

        if (task == null) throw new QueryOperationException("任务不存在");

        // 任务开始前两小时不允许取消
        if (task.getDeadline().isBefore(LocalDateTime.now().plusHours(2)))
            throw new UpdateOperationException("任务开始前两小时不允许取消");

        volunteerTaskApplyService.update(new LambdaUpdateWrapper<VolunteerTaskApply>()
                .eq(VolunteerTaskApply::getTaskId, dto.getTaskId())
                .eq(VolunteerTaskApply::getVolunteerId, dto.getVolunteerId())
                .set(VolunteerTaskApply::getStatus, "canceled")
                .set(VolunteerTaskApply::getFinishTime, LocalDateTime.now())
        );

        // 取消成功 更新任务人数要求
        update(new LambdaUpdateWrapper<VolunteerTask>()
                .eq(VolunteerTask::getId, dto.getTaskId())
                .set(VolunteerTask::getApplicantCount, task.getApplicantCount() - 1)
        );
    }

    @Override
    public List<TaskVo> getTakenTaskList() throws QueryOperationException {
        Long userId = Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());

        // 获取志愿者 ID
        VolunteerUserRel volunteerUserRel = volunteerUserRelService.getOne(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getUserId, userId)
                .select(VolunteerUserRel::getVolunteerId)
        );
        if (volunteerUserRel == null) throw new QueryOperationException("用户未绑定志愿者账号");

        Long volunteerId = volunteerUserRel.getVolunteerId();

        // 查出该志愿者的所有接单记录（按申请时间降序排列，最新的在前面）
        List<VolunteerTaskApply> taskApplyList = volunteerTaskApplyService.list(
                new LambdaQueryWrapper<VolunteerTaskApply>()
                        .eq(VolunteerTaskApply::getVolunteerId, volunteerId)
                        .orderByDesc(VolunteerTaskApply::getApplyTime)
        );

        // 如果没有任何接单记录，直接返回空列表
        if (taskApplyList.isEmpty()) {
            return new ArrayList<>();
        }

        // 提取所有涉及到的任务 ID（去重），并一次性查出这些任务信息
        List<Long> taskIds = taskApplyList.stream()
                .map(VolunteerTaskApply::getTaskId)
                .distinct()
                .collect(Collectors.toList());

        List<VolunteerTask> taskList = listByIds(taskIds);

        // 将任务列表转为 Map 在循环接单记录时快速获取任务详情
        Map<Long, VolunteerTask> taskMap = taskList.stream()
                .collect(Collectors.toMap(VolunteerTask::getId, task -> task));

        List<TaskVo> vos = new ArrayList<>();
        taskApplyList.forEach(apply -> {
            VolunteerTask task = taskMap.get(apply.getTaskId());

            // 防止任务被删除导致空指针
            if (task != null) {
                TaskVo taskVo = new TaskVo();
                // 复制任务基础信息
                BeanUtil.copyProperties(task, taskVo);

                // 填充发布方名称
                if (task.getPublisherId() != null) {
                    RescueStation station = rescueStationService.getById(task.getPublisherId());
                    if (station != null) {
                        taskVo.setPublisherName(station.getName());
                    }
                }

                // 填充当前接单记录的状态
                // 直接把 apply 表里的 status 赋给 VO
                taskVo.setApplyStatus(apply.getStatus());

                // 填充任务本身的发布状态
                taskVo.setTaskStatus(task.getStatus());

                vos.add(taskVo);
            }
        });

        return vos;
    }

    @Override
    public void arriveTask(Long id) throws QueryOperationException {
        Long userId = Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());

        // 获取志愿者 ID
        VolunteerUserRel volunteerUserRel = volunteerUserRelService.getOne(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getUserId, userId)
                .select(VolunteerUserRel::getVolunteerId)
        );
        if (volunteerUserRel == null) throw new QueryOperationException("用户未绑定志愿者账号");

        Long volunteerId = volunteerUserRel.getVolunteerId();

        // 此处仅做接单状态更新 简单进行定位打卡 定位逻辑在前端
        volunteerTaskApplyService.update(new LambdaUpdateWrapper<VolunteerTaskApply>()
                .eq(VolunteerTaskApply::getTaskId, id)
                .eq(VolunteerTaskApply::getVolunteerId, volunteerId)
                .set(VolunteerTaskApply::getStatus, "ongoing")
        );
    }

    @Override
    public String generateSignOutCode(Long id) {
        // 先走缓存 避免出现多个签退码
        String code = redis.opsForValue().get(CommonConstants.SIGN_OUT_CODE + id);
        if (StrUtil.isNotBlank(code)) {
            return code;
        }

        int[] signOutCode = NumberUtil.generateRandomNumber(1000, 9999, 1);
        redis.opsForValue().set(CommonConstants.SIGN_OUT_CODE + id, String.valueOf(signOutCode[0]), 24, TimeUnit.HOURS);

        log.info("[{}] 任务 {} 生成签退码 [{}]", LocalDateTimeUtil.format(LocalDateTime.now(), DatePattern.NORM_DATETIME_PATTERN), id, signOutCode[0]);
        return String.valueOf(signOutCode[0]);
    }

    @Override
    public void verifySignOutCode(VerifySignOutDto dto) throws VerifySignOutCodeException, QueryOperationException {
        String code = redis.opsForValue().get(CommonConstants.SIGN_OUT_CODE + dto.getId());

        Long userId = Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());

        // 获取志愿者 ID
        VolunteerUserRel volunteerUserRel = volunteerUserRelService.getOne(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getUserId, userId)
                .select(VolunteerUserRel::getVolunteerId)
        );
        if (volunteerUserRel == null) throw new QueryOperationException("用户未绑定志愿者账号");

        Long volunteerId = volunteerUserRel.getVolunteerId();

        if (code != null && code.equals(dto.getCode())) {
            // 验证通过
            volunteerTaskApplyService.update(new LambdaUpdateWrapper<VolunteerTaskApply>()
                    .eq(VolunteerTaskApply::getTaskId, dto.getId())
                    .eq(VolunteerTaskApply::getVolunteerId, volunteerId)
                    .set(VolunteerTaskApply::getStatus, "completed")
            );
        } else {
            throw new VerifySignOutCodeException("签退码错误");
        }

        // 结算数据 获取初始数据
        VolunteerStat volunteerStat = volunteerStatService.getOne(new LambdaQueryWrapper<VolunteerStat>()
                .eq(VolunteerStat::getVolunteerId, volunteerId)
        );

        VolunteerTask task = getOne(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getId, dto.getId())
        );

        // 统计签退人数 获取应当签退人数
        Integer applicantCount = task.getApplicantCount();
        int realSignOutCount = 0;

        if (volunteerStat != null) {
            // 累计奖励分数
            volunteerStat.setPoints(volunteerStat.getPoints() + task.getReward());
            // 累计完成任务次数
            volunteerStat.setCompletedTasks(volunteerStat.getCompletedTasks() + 1);
            //累计服务时长 任务开始时间与完成时间之间的时间差
            LocalDateTime now = LocalDateTime.now();
            Duration between = LocalDateTimeUtil.between(task.getDeadline(), now);
            volunteerStat.setServiceHours(volunteerStat.getServiceHours() + (int) between.toMinutes());

            // 更新数据
            volunteerStatService.updateById(volunteerStat);

            volunteerTaskApplyService.update(new LambdaUpdateWrapper<VolunteerTaskApply>()
                    .eq(VolunteerTaskApply::getTaskId, dto.getId())
                    .eq(VolunteerTaskApply::getVolunteerId, volunteerId)
                    .set(VolunteerTaskApply::getFinishTime, now)
            );

            realSignOutCount++;
        }

        if (realSignOutCount == applicantCount) {
            // 所有参与者完成签退 更新任务状态为 completed
            update(new LambdaUpdateWrapper<VolunteerTask>()
                    .eq(VolunteerTask::getId, dto.getId())
                    .set(VolunteerTask::getStatus, "done")
            );

            // 清除签退码缓存
            redis.delete(CommonConstants.SIGN_OUT_CODE + dto.getId());
        }
    }
}
