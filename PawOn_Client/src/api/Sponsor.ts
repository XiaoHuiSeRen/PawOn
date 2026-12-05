import request from "@/Utils/request.ts"
import {type SponsorApplicationDto, type SponsorPlan} from "@/types/Sponsor.ts";

// 获取助养方案
export function getSponsorPlans(): Promise<SponsorPlan[]> {
    return request.get("/sponsor/getPlanList")
}

// 提交助养申请
export function submitSponsorApplication(data: SponsorApplicationDto) {
    return request.post("/sponsorApplication/submit", data)
}
