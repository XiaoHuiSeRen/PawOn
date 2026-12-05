// 救助站信息单元
export interface StationInfo {
    id: number;
    name: string;
}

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

// 领养申请列表 图表
export interface AdoptionApplicationDto {
    id: number;
    applicant: string;
    animalName: string;
    animalType: string;
    applicationDate: string;
    status: string;
}

// 捐赠筛选参数
export interface DonationFilterVo {
    donor?: string;
    receiverStation?: string;
    status?: string;
    startTime?: string;
    endTime?: string;

    stationId?: number;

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
    // 动物状态
    status?: string;
    // 救助站ID
    stationId: number;

    pageNum?: number;
    pageSize?: number;
}

export interface AdoptableAnimal {
    /** 主键 */
    id: number
    /** 名字 */
    name: string
    /** 封面图 URL */
    cover: string
    /** 性别：male / female / unknown */
    gender: 'male' | 'female' | 'unknown'
    /** 类型：cat / dog / other */
    animalType: 'cat' | 'dog' | 'other'
    /** 年龄（岁），0 表示不足一岁 */
    age: number
    /** 月龄，age 为 0 时使用 */
    ageMonth: number | null
    /** 所在城市 */
    city: string
    /** 所在区域 */
    district: string
    /** 所在省份 */
    province: string
    /** 标签 */
    tags: string[]
}

/** 待领养动物实体 */
export interface AdoptAnimalDetail {
    /** 主键 */
    id: number
    /** 所属救助站 ID */
    stationId: number
    /** 救助站名称 */
    stationName: string
    /** 名字 */
    name: string
    /** 封面图 */
    cover: string
    /** 性别：male / female / unknown */
    gender: string
    /** 类型：cat / dog */
    animalType: string
    /** 品种 */
    breed: string
    /** 年龄（岁） */
    age: number
    /** 不足一岁时的月龄 */
    ageMonth: number
    /** 体重（kg） */
    weight: number
    /** 毛色 */
    color: string
    /** 是否绝育：0否 1是 */
    isSterilized: boolean
    /** 是否已接种疫苗：0否 1是 */
    isVaccinated: boolean
    /** 是否已驱虫：0否 1是 */
    isDewormed: boolean
    /** 健康状况：健康/亚健康/患病中 */
    healthStatus: string
    /** 残疾/特殊情况说明 */
    disability: string
    /** 性格描述 */
    characterDesc: string
    /** 救助故事 */
    rescueStory: string
    /** 领养要求 */
    adoptRequire: string
    /** 省 */
    province: string
    /** 市 */
    city: string
    /** 区 */
    district: string
    /** 发布时间 */
    publishTime: string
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

    stationId: number;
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

    stationId?: number;
}

// 任务对象
export interface TaskVo extends VolunteerTask {
    publisherName?: string;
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


