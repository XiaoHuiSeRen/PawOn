package com.pawon.volunteer.tasks;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pawon.volunteer.domain.VolunteerStat;
import com.pawon.volunteer.domain.VolunteerTask;
import com.pawon.volunteer.domain.VolunteerTaskApply;
import com.pawon.volunteer.domain.VolunteerUserRel;
import com.pawon.volunteer.service.IVolunteerStatService;
import com.pawon.volunteer.service.IVolunteerTaskApplyService;
import com.pawon.volunteer.service.IVolunteerTaskService;
import com.pawon.volunteer.service.IVolunteerUserRelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component("volunteerTasks")
@Slf4j
public class VolunteerTasks {

    @Autowired
    private IVolunteerTaskService volunteerTaskService;

    @Autowired
    private IVolunteerTaskApplyService volunteerTaskApplyService;

    @Autowired
    private IVolunteerStatService volunteerStatService;

    @Autowired
    private IVolunteerUserRelService volunteerUserRelService;

    @Scheduled(cron = "0 0/1 * * * ?")
    public void updateVolunteerTaskStatus() {
        // 同步委托任务进行状态 获取当前时间 秒数为0
        LocalDateTime now = LocalDateTime.now().withSecond(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String currentDateTime = now.format(formatter);

        // 获取于当前时间开始的委托任务
        List<VolunteerTask> volunteerTasks = volunteerTaskService.list(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getDeadline, currentDateTime)
        );

        if (volunteerTasks != null && !volunteerTasks.isEmpty()) {
            // 使用 Map 来存储更新结果，键为任务 ID，值为更新是否成功
            Map<Long, Boolean> updateResult = new HashMap<>();
            for (VolunteerTask volunteerTask : volunteerTasks) {
                // 更新委托任务状态
                boolean update = volunteerTaskService.update(new LambdaUpdateWrapper<VolunteerTask>()
                        .eq(VolunteerTask::getId, volunteerTask.getId())
                        .set(VolunteerTask::getStatus, "ongoing")
                );
                updateResult.put(volunteerTask.getId(), update);
            }

            updateResult.forEach((taskId, result) -> {
                log.info("[委托] [{}] 更新委托任务进行状态完成, 任务 ID: {}, 更新结果: {}", LocalDateTime.now().format(formatter), taskId, result ? "成功" : "失败");
            });
        }
    }

    @Scheduled(cron = "0 0/30 * * * ?")
    public void penalizedTaskHandling() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 违规任务判定 爽约 如果当前时间超出任务开始时间24H 未打卡 判定为爽约 状态置为 penalized 未打卡情况下 状态为 waiting
        List<VolunteerTaskApply> waitingApplies = volunteerTaskApplyService.list(new LambdaQueryWrapper<VolunteerTaskApply>()
                .eq(VolunteerTaskApply::getStatus, "waiting")
        );

        if (!waitingApplies.isEmpty()) {
            List<Long> waitTaskIds = waitingApplies.stream().map(VolunteerTaskApply::getTaskId).distinct().collect(Collectors.toList());
            Map<Long, VolunteerTask> waitTaskMap = volunteerTaskService.listByIds(waitTaskIds).stream()
                    .collect(Collectors.toMap(VolunteerTask::getId, t -> t));

            for (VolunteerTaskApply apply : waitingApplies) {
                VolunteerTask task = waitTaskMap.get(apply.getTaskId());
                if (task != null && task.getDeadline() != null) {
                    // 超出任务开始时间 24H
                    if (now.isAfter(task.getDeadline().plusDays(1))) {
                        boolean update = volunteerTaskApplyService.update(new LambdaUpdateWrapper<VolunteerTaskApply>()
                                .eq(VolunteerTaskApply::getId, apply.getId())
                                .set(VolunteerTaskApply::getStatus, "penalized")
                                .set(VolunteerTaskApply::getRemark, "未打卡爽约")
                        );
                        log.info("[委托] [{}] 爽约判定, 接单 ID: {}, 结果: {}", now.format(formatter), apply.getId(), update ? "成功" : "失败");
                    }
                }
            }
        }

        // 不签退判定 状态为 ongoing 的委托任务 如果当前时间超出任务开始时间24H 未签退 判定为不签退 状态置为 penalized
        List<VolunteerTaskApply> ongoingApplies = volunteerTaskApplyService.list(new LambdaQueryWrapper<VolunteerTaskApply>()
                .eq(VolunteerTaskApply::getStatus, "ongoing")
                .isNull(VolunteerTaskApply::getFinishTime)
        );

        if (!ongoingApplies.isEmpty()) {
            for (VolunteerTaskApply apply : ongoingApplies) {
                // 以接单时间（或者实际打卡时间）为基准往后推 24 小时
                LocalDateTime checkInTime = apply.getApplyTime();

                if (checkInTime != null && now.isAfter(checkInTime.plusDays(1))) {
                    boolean update = volunteerTaskApplyService.update(new LambdaUpdateWrapper<VolunteerTaskApply>()
                            .eq(VolunteerTaskApply::getId, apply.getId())
                            .set(VolunteerTaskApply::getStatus, "penalized")
                            .set(VolunteerTaskApply::getRemark, "超时未签退")
                    );
                    log.info("[委托] [{}] 未签退判定, 接单 ID: {}, 结果: {}", now.format(formatter), apply.getId(), update ? "成功" : "失败");
                }
            }
        }
    }

}
