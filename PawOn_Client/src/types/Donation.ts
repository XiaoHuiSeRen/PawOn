/** 创建捐赠订单 DTO */
export interface DonationOrderDto {
    /** 捐赠用途：food/medical/facility/any */
    purpose: string
    /** 捐赠金额（元） */
    amount: number
    /** 指定救助站 ID，不传则由平台统一分配 */
    stationId?: number | null
    /** 捐赠人称呼 */
    name?: string
    /** 手机号 */
    phone: string
    /** 邮箱 */
    email?: string
    /** 是否匿名 */
    anonymous: boolean
}

// 调用支付接口
export interface PayResultDto {
    /** 订单 ID */
    outTradeNo: string
    /** 总金额（元） */
    totalAmount: string
    /** 支付标题 */
    subject: string
}


