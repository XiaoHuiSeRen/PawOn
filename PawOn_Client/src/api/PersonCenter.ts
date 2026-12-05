import request from "@/Utils/request.ts"
import type {
    AdoptionApplication,
    AnimalReport, PayOrder,
    RescueApplication,
    SponsorApplication,
    SponsorOrderDto, SponsorRelation
} from "@/types/PersonCenter.ts";

// 获取救援申请列表
export function getRescueApplyList(pageNum: number): Promise<AnimalReport[]> {
    return request.get(`/report/getMyReports?pageNum=${pageNum}&pageSize=12`)
}

// 获取助养申请
export function getSponsorApplyList(pageNum: number): Promise<SponsorApplication[]> {
    return request.get(`/sponsorApplication/getSponsorApplicationList?pageNum=${pageNum}&pageSize=12`)
}

// 获取领养申请
export function getAdoptionApplyList(pageNum: number): Promise<AdoptionApplication[]> {
    return request.get(`/adoptionApplication/getAdoptionApplications?pageNum=${pageNum}&pageSize=12`)
}

// 获取救助站申请
export function getShelterApplyList(pageNum: number): Promise<RescueApplication[]> {
    return request.get(`/rescue/getShelterApplicationList?pageNum=${pageNum}&pageSize=12`)
}

// 创建助养订单
export function createSponsorOrder(sponsorOrderDto: SponsorOrderDto): Promise<string> {
    return request.post(`/sponsorApplication/createOrder`,sponsorOrderDto)
}

// 获取助养列表
export function getSponsorList(pageNum: number): Promise<SponsorRelation[]> {
    return request.get(`/sponsorRelation/list?pageNum=${pageNum}&pageSize=12`)
}

// 获取所有订单
export function getAllOrders(pageNum: number): Promise<PayOrder> {
    return request.get(`/pay/all?pageNum=${pageNum}&pageSize=12`)
}
