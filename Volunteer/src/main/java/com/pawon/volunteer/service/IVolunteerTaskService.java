package com.pawon.volunteer.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.Exception.UpdateOperationException;
import com.pawon.common.Exception.VerifySignOutCodeException;
import com.pawon.volunteer.domain.VolunteerTask;
import com.pawon.volunteer.domain.dto.*;
import com.pawon.volunteer.domain.vo.TaskVo;
import com.pawon.volunteer.domain.vo.VolunteerStaticCardVo;
import com.pawon.volunteer.domain.vo.VolunteerUserInfoVo;


import java.util.List;


/**
 * <p>
 * 志愿者委托任务表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-10-22
 */
public interface IVolunteerTaskService extends IService<VolunteerTask> {

    VolunteerStaticCardVo statCard(Long stationId);

    List<TaskVo> getTaskList(TaskFilterDto dto);

    VolunteerTask getTaskDetail(Long id) throws QueryOperationException;

    void editTask(TaskVo task);

    void addTask(VolunteerTask task);

    VolunteerUserInfoVo getUserInfo();

    List<TaskVo> getUserTaskList(TaskFilterOfVolunteerSideDto dto);

    TaskVo getTaskDetailForVolunteer(Long id) throws QueryOperationException;

    void takeTask(TakeTaskDto dto) throws UpdateOperationException, QueryOperationException;

    void cancelTakeTask(CancelTaskDto dto) throws UpdateOperationException, QueryOperationException;

    List<TaskVo> getTakenTaskList() throws QueryOperationException;

    void arriveTask(Long id) throws QueryOperationException;

    String generateSignOutCode(Long id);

    void verifySignOutCode(VerifySignOutDto dto) throws VerifySignOutCodeException, QueryOperationException;
}
