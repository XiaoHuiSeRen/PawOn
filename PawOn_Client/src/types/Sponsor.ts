export interface SponsorPlan {
    value: string
    icon: string
    label: string
    amount: number
    unit: string
    desc: string
    items: string[]
}

/** 助养申请表单 DTO */
export interface SponsorApplicationDto {
    /** 助养方案：basic/standard/premium */
    plan: string
    /** 助养的动物 ID 列表 */
    animalIds: number[]
    /** 申请人称呼 */
    name: string
    /** 手机号 */
    phone: string
    /** 微信号 */
    wechat: string
    /** 留言 */
    message?: string
    /** 是否同意条款 */
    agree: boolean
    /** 合计金额 */
    totalAmount: number
}