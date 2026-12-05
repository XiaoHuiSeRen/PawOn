/** 支付结果 */
export interface PayResultVo {
    /** 商户订单号 */
    outTradeNo: string
    /** 二维码 base64 图片 */
    qrCodeUrl: string
    /** 支付状态 */
    status: string
}