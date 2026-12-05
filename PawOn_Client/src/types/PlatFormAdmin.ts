// 趋势图表数据
export interface TrendDto {
    period: string;
    xAxis: string[];
    rescued: number[];
    adopted: number[];
}

// 种类统计图表数据
export interface SpeciesDistributionDto {
    animalType: string;
    value: number;
    color: string;
}

// 救助站动物数量图表统计
export interface StationAnimalCountDto {
    stationName: string;
    animalCount: number;
}

// 领养申请列表 图表
export interface AdoptionApplicationDto {
    id: number;
    applicant: string;
    animalName: string;
    animalType: string;
    applicationDate: string;
    status: string;
}

// 救助站申请列表 图表
export interface StationApplicationDto {
    id: number;
    name: string;
    applicant: string;
    mode: string;
    city: string;
    status: string;
    createAt: string;
}

// 救助站申请详情
export interface StationApplicationDetailDto {
    /** 主键 */
    id: number

    /** 申请人用户 ID */
    userId: number

    /** 申请人用户名称 */
    applicantName: string

    /** 模式：create成立 / join入驻 */
    mode: 'create' | 'join' | string

    /** 救助站名称 */
    name: string

    /** 联系人 */
    contactName: string

    /** 手机号 */
    phone: string

    /** 微信号 */
    wechat: string

    /** 所在城市 */
    city: string

    /** 详细地址 */
    address: string

    /** 成立年份 */
    foundYear: number

    /** 现有动物数 */
    animalCount: number

    /** 收容场所：自有场所 / 租赁场所 / 合作寄养点 */
    venueType: string

    /** 救助站简介 */
    intro: string

    /** 状态：pending待审核 / passed通过 / rejected拒绝 / canceled取消 */
    status: 'pending' | 'passed' | 'rejected' | 'canceled' | string

    /** 审核备注 */
    reviewRemark: string

    /** 提交时间 */
    createdAt: string

    /** 更新时间 */
    updatedAt: string
}

// 救助站申请管理 顶部数据卡片
export interface StationApplicationOverviewCardDto {
    totalApplications: number;
    pendingApplications: number;
    passedApplications: number;
    rejectedApplications: number;
}

// 救助站列表查询 筛选条件
export interface StationFilterDto {
    // 救助站名称
    name?: string;
    // 所在城市
    city?: string;
    // 状态
    status?: string;
    // 加入类型
    type?: string;

    pageNum: number;
    pageSize: number;
}


// 动物总览数据卡片
export interface AnimalOverviewCardDto {
    // 总动物数量
    totalAnimals: number;
    // 可领养数量
    totalAvailable: number;
    // 被领养数量
    totalAdopted: number;
    // 领养审核中数量
    totalAdopting: number;
}

// 动物列表查询参数
export interface RegisteredAnimalsDto {
    // 动物名称
    name?: string;
    // 动物ID
    id?: number;
    // 动物类型
    animalType?: string;
    // 动物品种
    breed?: string;
    // 所属救助站ID
    stationId?: number;
    // 所属救助站
    belongToStation: string;
    // 动物状态
    status?: string;

    pageNum?: number;
    pageSize?: number;
}

// 救助站管理 顶部数据卡片
export interface StationOverviewCardDto {
    stationCount: number;
    activeCount: number;
    disableCount: number;
    animalCount: number;
}

// 救助站管理筛选栏
export interface StationFilterVo {
    // 救助站名称
    name?: string;
    // 所在城市
    city?: string;
    // 状态
    status?: string;
    // 加入类型
    type?: string;

    pageNum: number;
    pageSize: number;
}


// 救助站列表
export interface RescueStationListDto {
    /** 主键 */
    id: number

    /** 救助站名称 */
    name: string

    /** 联系人 */
    contactName: string | null

    /** 联系电话 */
    phone: string | null

    /** 所在城市 */
    city: string | null

    /** 现有动物数 */
    animalCount: number | null

    /** 状态：active正常/disabled停用 */
    status: 'active' | 'disabled' | string

    /** 加入类型：自建 create/入驻 join */
    type: 'create' | 'join' | string

    /** 入驻时间 */
    joinedAt: string | null
}

// 救助站详细信息
export interface StationDetailDto {
    /** 主键 */
    id: number

    /** 负责人用户 ID */
    userId?: number

    /** 来源申请 ID */
    applicationId: number

    /** 救助站名称 */
    name?: string

    /** 联系人 */
    contactName?: string

    /** 联系电话 */
    phone?: string

    /** 微信号 */
    wechat?: string

    /** 所在城市 */
    city?: string

    /** 详细地址 */
    address?: string

    /** 成立年份 */
    foundYear?: number

    /** 现有动物数 */
    animalCount?: number

    /** 收容场所 */
    venueType?: string

    /** 救助站简介 */
    intro?: string

    /** Logo 图片地址 */
    logo?: string | null

    /** 状态：active正常/disabled停用 */
    status?: 'active' | 'disabled' | string

    /** 加入类型：自建 create/入驻 join */
    type?: 'create' | 'join' | string

    /** 入驻时间 */
    joinedAt?: string

    /** 创建时间 */
    createdAt?: string

    /** 更新时间 */
    updatedAt?: string

    /** 救助站负责人 */
    stationPersonResponsible?: string

    /** 负责人邮箱 */
    stationPersonEmail?: string

    /** 负责人电话 */
    stationPersonPhone?: string
}

// 用户简略参数
export interface UserBriefParam {
    /** 用户ID */
    id: number
    /** 用户名 */
    nickname: string
}

// 用户管理数据卡片
export interface UserManagementCardDto {
    /** 用户总数 */
    totalUsers: number
    /** 激活用户数 */
    activeUsers: number
    /** 禁用用户数 */
    disabledUsers: number
}

// 用户列表查询参数
export interface UserListQueryParam {
    pageNum: number
    pageSize: number
    /** 昵称 */
    nickname?: string
    /** 手机号 */
    phone?: string
    /** 状态 */
    status?: string
}

// 用户列表数据
export interface UserListVo {
    id: number
    username: string
    nickname: string
    email: string
    phone: string
    status: number
    createTime: string
}

// 领养申请数据卡片
export interface AdoptionApplicationCardVo {
    totalAdoptionApplicationCount: number;
    pendingAdoptionApplicationCount: number;
    adoptedAdoptionApplicationCount: number;
    rejectedAdoptionApplicationCount: number;
}

// 领养筛选参数
export interface AdoptionFilterVo {
    pageNum: number;

    pageSize: number;

    applicant?: string;

    phone?: string;

    status?: string;

    startTime?: string;

    endTime?: string;
}

// 领养申请列表 详细单体信息
export interface AdoptionApplicationVo {
    // 申请ID
    id: number;

    // 申请人昵称
    applicant: string;

    // 申请人电话
    applicantPhone: string;

    // 动物名称
    animalName: string;

    // 动物类型
    animalType: string;

    // 申请日期
    applicationDate: string;

    // 申请状态
    status: string;

    // 动物id
    animalId: number;

    // 所属救助站id
    stationId: number;

    // 所属救助站名称
    stationName: string;
}

// 审核结果请求对象
export interface ReviewResultDto {
    /** 审请id */
    id: number;
    /** 审核结果 */
    status: string;
    /** 审核备注 */
    remark?: string;
}

// 捐赠数据顶部卡片
export interface DonationDataCardDto {
    totalDonationsCount: number;
    totalDonationsAmount: number;
    totalDonationsUsersCount: number;
}

// 捐赠筛选参数
export interface DonationFilterVo {
    donor?: string;
    receiverStation?: string;
    status?: string;
    startTime?: string;
    endTime?: string;

    pageNum?: number;
    pageSize?: number;
}

// 捐赠记录实体类
export interface DonationOrder {
    /** 主键 */
    id: number

    /** 订单号 */
    orderNo: string

    /** 用户 ID */
    userId: number

    /** 捐赠用途 */
    purpose: string

    /** 金额 */
    amount: number

    /** 指定救助站 */
    stationId: number

    /** 捐赠人称呼 */
    donorName: string

    /** 手机号 */
    phone: string

    /** 邮箱 */
    email: string

    /** 是否匿名 */
    anonymous: boolean

    /** 支付状态 */
    paymentStatus: string

    /** 支付时间 */
    paidAt: string

    /** 创建时间 */
    createdAt: string

    /** 更新时间 */
    updatedAt: string
}

// 捐赠记录详情实体类
export interface DonationOrderDetail extends DonationOrder {
    /** 指定救助站 */
    stationName: string
}

// 志愿者审核数据卡片
export interface VolunteerApplicationCardDto {
    totalApplicationsCount: number;
    pendingApplicationsCount: number;
    passedApplicationsCount: number;
    rejectedApplicationsCount: number;
}

// 志愿者审核筛选参数
export interface VolunteerFilterVo {
    name?: string;
    phone?: string;
    status?: string;

    startTime?: string;
    endTime?: string;

    pageNum: number
    pageSize: number
}

// 志愿者审核列表 详细单体信息
export interface VolunteerApplication {
    /** 主键 */
    id: number

    /** 关联用户 ID */
    userId: number

    /** 称呼 */
    name: string

    /** 手机号 */
    phone: string

    /** 微信号 */
    wechat: string

    /** 年龄 */
    age: number

    /** 所在城市 */
    city: string

    /** 职业 */
    occupation: string

    /** 服务方向，逗号分隔 */
    roles: string

    /** 可服务时间，逗号分隔 */
    availableTime: string

    /** 个人介绍 */
    intro: string

    /** 状态：pending待审核/passed通过/rejected拒绝/canceled取消 */
    status: string

    /** 审核备注 */
    reviewRemark: string

    /** 提交时间 */
    createdAt: string

    /** 更新时间 */
    updatedAt: string
}

// 志愿者管理页面顶部数据卡片
export interface VolunteerManagementCardDto {
    totalVolunteersCount: number;
    totalActiveCount: number;
    totalDisableCount: number;
    totalServiceHours: number;
}

// 志愿者实体
export interface Volunteer {
    /** 主键 */
    id: number

    /** 关联用户 ID */
    userId?: number | null

    /** 称呼 */
    name?: string | null

    /** 手机号 */
    phone?: string | null

    /** 微信号 */
    wechat?: string | null

    /** 年龄 */
    age?: number | null

    /** 所在城市 */
    city?: string | null

    /** 职业 */
    occupation?: string | null

    /** 服务方向，逗号分隔 */
    roles?: string | null

    /** 可服务时间，逗号分隔 */
    availableTime?: string | null

    /** 个人介绍 */
    intro?: string | null

    /** 状态：pending 待审核 / passed 通过 / rejected 拒绝 / canceled 取消 */
    status?: VolunteerStatus | string | null

    /** 审核备注 */
    reviewRemark?: string | null

    /** 提交时间 */
    createdAt?: string | null

    /** 更新时间 */
    updatedAt?: string | null

    /** 账户状态 */
    accountStatus?: VolunteerUserStatus | string | null
}

/** 志愿者申请状态 */
export type VolunteerStatus = 'pending' | 'passed' | 'rejected' | 'canceled'

/** 志愿者申请状态 */
export type VolunteerUserStatus = 'active' | 'disabled'

// 救助报告管理顶部数据卡片
export interface AidReportCardDto {
    totalAids: number;
    // 0
    pendingAids: number;
    // 2
    rescuingAids: number;
    // 3
    completedAids: number;
}

// 救助报告管理 筛选参数
export interface AidReportFilterVo {
    pageNum: number
    pageSize: number
    status?: number
}

/**
 * 流浪动物求助报告表
 */
export interface AnimalReport {
    /** 主键 */
    id: number

    /** 发现地点 */
    location: string

    /** 发现时间 */
    foundTime: string

    /** 是否仍在原地：yes/no/unsure */
    stillThere: string

    /** 动物类型：cat/dog/other */
    animalType: string

    /** 是否受伤：yes/no/unsure */
    injured: string

    /** 伤情/身体状况描述 */
    conditionDesc: string

    /** 报告人称呼 */
    reporterName: string

    /** 手机号 */
    phone: string

    /** 微信号（选填） */
    wechat: string

    /** 是否愿意现场协助：yes/no/maybe */
    canHelp: string

    /** 补充说明 */
    remark: string

    /** 是否同意条款：0否 1是 */
    agree: boolean

    /** 状态：0待处理 1已对接 2救助中 3已完成 4已关闭 */
    status: number

    /** 受理的救助站的id */
    stationId: number

    /** 审核备注 */
    reviewNotes: string

    /** 提交时间 */
    createdAt: string

    /** 更新时间 */
    updatedAt: string
}

// 获取救助报告详情
export interface AnimalReportDetail extends AnimalReport {
    // 救助站名称
    stationName: string;
    // 救助站联系方式
    stationContact: string;
}

// 委托发布数据卡片
export interface TaskCardVo {
    totalTasksCount: number;
    totalRecruitingTaskCount: number;
    totalOngoingTaskCount: number;
    totalDoneTaskCount: number;
}

// 筛选参数
export interface TaskFilterDto {
    /** 标题（模糊查询） */
    title?: string;

    /** 任务类型 */
    type?: string;

    /** 状态：recruiting/ongoing/done/canceled */
    status?: string;

    /** 开始时间，格式：yyyy-MM-dd HH:mm:ss */
    startTime?: string;

    /** 结束时间，格式：yyyy-MM-dd HH:mm:ss */
    endTime?: string;

    pageNum?: number;
    pageSize?: number;
}

// 任务实体类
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

    /** 截止时间/任务执行时间 */
    deadline?: string;

    /** 委托地点 */
    location?: string;

    /** 状态：recruiting招募中/ongoing进行中/done已完成/canceled已取消 */
    status?: string;

    /** 发布时间 */
    createdAt?: string;

    /** 更新时间 */
    updatedAt?: string;
}

// 任务对象
export interface TaskVo extends VolunteerTask {
    publisherName?: string;
}



