/** 流浪动物求助报告 */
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
    /** 提交时间 */
    createdAt: string
    /** 更新时间 */
    updatedAt: string
}

/** 领养申请表 */
export interface AdoptionApplication {
    /** 主键 */
    id: number
    /** 动物 ID */
    animalId: number
    /** 救助站 ID */
    stationId: number
    /** 申请人称呼 */
    applicantName: string
    /** 手机号 */
    phone: string
    /** 微信号 */
    wechat: string
    /** 年龄 */
    age: number
    /** 职业 */
    occupation: string
    /** 居住城市 */
    city: string
    /** 住房情况：自有/租房/合租 */
    housing: string
    /** 是否有养宠经验：0否 1是 */
    hasPetExp: boolean
    /** 家人是否同意：0否 1是 */
    familyAgree: boolean
    /** 房东是否同意（租房时） */
    landlordAgree: boolean
    /** 领养理由 */
    reason: string
    /** 状态：pending待审核/passed通过/rejected拒绝/canceled取消 */
    status: string
    /** 审核备注 */
    reviewRemark: string
    /** 提交时间 */
    createdAt: string
    /** 更新时间 */
    updatedAt: string
}

/** 助养申请表 */
export interface SponsorApplication {
    /** 主键 */
    id: number
    /** 申请人用户 ID */
    userId: number
    /** 助养方案：basic/standard/premium */
    plan: string
    /** 助养动物 ID 列表，逗号分隔 */
    animalIds: string
    /** 申请人称呼 */
    applicantName: string
    /** 手机号 */
    phone: string
    /** 微信号 */
    wechat: string
    /** 留言 */
    message: string
    /** 合计金额（元） */
    totalAmount: number
    /** 状态：pending待审核/passed通过/rejected拒绝/canceled取消 */
    status: string
    /** 审核备注 */
    reviewRemark: string
    /** 提交时间 */
    createdAt: string
    /** 更新时间 */
    updatedAt: string
    /** 支付状态：pending待支付/paid已支付/canceled取消 */
    isPay: string
}

/** 救助站申请表 */
export interface RescueApplication {
    /** 主键 */
    id: number
    /** 申请人用户 ID */
    userId: number
    /** 模式：create成立/join入驻 */
    mode: string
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
    /** 收容场所：自有场所/租赁场所/合作寄养点 */
    venueType: string
    /** 救助站简介 */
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

/** 创建助养订单 DTO */
export interface SponsorOrderDto {
    /** 来源助养申请 ID */
    applicationId: number
    /** 助养动物 ID 列表 */
    animalIds: number[]
    /** 助养方案：basic/standard/premium */
    plan: string
    /** 合计金额（元） */
    totalAmount: number
}

/** 支付订单表 */
export interface PayOrder {
    /** 主键 */
    id: number
    /** 用户ID */
    userId: number
    /** 商户订单号 */
    outTradeNo: string
    /** 金额（元） */
    amount: number
    /** 商品标题 */
    subject: string
    /** 支付渠道：alipay/wechat */
    channel: string
    /** 支付平台流水号 */
    tradeNo: string
    /** 状态：unpaid/paid/failed/refunded */
    status: string
    /** 二维码链接 */
    qrCode: string
    /** 支付时间 */
    paidAt: string
    /** 创建时间 */
    createdAt: string
    /** 更新时间 */
    updatedAt: string
}

// 我助养的
export interface SponsorRelation {
    /** 主键 */
    id: number

    /** 助养人用户 ID */
    userId: number

    /** 被助养动物 ID */
    animalId: number

    /** 所属救助站 ID */
    stationId: number

    /** 来源申请 ID */
    applicationId: number

    /** 助养方案：basic / standard / premium */
    plan: 'basic' | 'standard' | 'premium' | string

    /** 每月助养金额（元） */
    amount: number

    /** 状态：active助养中 / paused暂停 / ended已结束 */
    status: 'active' | 'paused' | 'ended' | string

    /** 开始助养时间 */
    startedAt: string

    /** 结束助养时间 */
    endedAt: string

    /** 创建时间 */
    createdAt: string

    /** 更新时间 */
    updatedAt: string
}