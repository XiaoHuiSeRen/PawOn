package com.pawon.volunteer.domain.vo;

import com.pawon.volunteer.domain.VolunteerTask;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class TaskVo extends VolunteerTask {

    // 发布方名称
    private String publisherName;

    // 该账户对于该任务的接取状态
    private String applyStatus;

    // 任务状态
    private String taskStatus;
}
