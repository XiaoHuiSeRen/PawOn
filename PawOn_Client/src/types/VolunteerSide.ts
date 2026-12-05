// 用户信息
export interface VolunteerUserInfoVo {
    volunteerId?: number;
    nickname?: string;
    points?: number;
    creditScore?: number;
    completedTasks?: number;
    serviceHours?: number;
    createdAt?: string;
}

// 任务列表筛选参数
export interface VolunteerUserListQuery {
    taskName?: string;
    taskType?: string;

    pageNum?: number;
    pageSize?: number;
}

// 任务对象
export interface TaskVo extends VolunteerTask {
    publisherName?: string;
    applyStatus?: string;
    taskStatus?: string;
}

// 任务实体
export interface VolunteerTask {
    /** 主键 */
    id?: number;

    /** 发布方类型：platform平台 / station救助站 */
    publisherType?: string;

    /** 发布方 ID（如果是救助站发布，存救助站 ID；平台发布可为空） */
    publisherId?: number;

    /** 委托标题 */
    title?: string;

    /** 任务类型：日常照料/宣传推广/拍摄记录/活动策划/运输接送/技术支持/领养回访/物资募集 */
    type?: string;

    /** 任务详细描述 */
    description?: string;

    /** 奖励积分 */
    reward?: number;

    /** 需求人数 */
    needCount?: number;

    /** 当前已接单/报名人数 */
    applicantCount?: number;

    /** 截止时间/任务执行时间，格式：yyyy-MM-dd HH:mm:ss */
    deadline?: string;

    /** 委托地点 */
    location?: string;

    /** 状态：recruiting招募中/ongoing进行中/done已完成/canceled已取消 */
    status?: string;

    /** 发布时间，格式：yyyy-MM-dd HH:mm:ss */
    createdAt?: string;

    /** 更新时间，格式：yyyy-MM-dd HH:mm:ss */
    updatedAt?: string;
}

// 接取任务
export interface AcceptTask {
    taskId: number;
    volunteerId: number;
}

// 取消接取任务
export interface CancelTask {
    taskId: number;
    volunteerId: number;
}

// 签退码校验
export interface VerifySignOut {
    id: number;
    code: string;
}

