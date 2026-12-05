import request from "@/Utils/request.ts"
import type {DonationOrderDto, PayResultDto} from "@/types/Donation.ts";
import type {PayResultVo} from "@/types/Pay.ts";

// 创建捐赠订单
export function createDonationOrder(data: DonationOrderDto): Promise<string> {
    return request.post("/donation/create", data)
}

// 支付订单
export function payOrder(data: PayResultDto): Promise<PayResultVo> {
    return request.post("/pay/create", data)
}

// 查询支付状态
export function queryPayStatus(outTradeNo: string): Promise<string> {
    return request.get(`/pay/query/${outTradeNo}`)
}