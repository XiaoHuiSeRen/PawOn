import request from "@/Utils/request.ts"
import type {VolunteerApplicationDto} from "@/types/VolunteerApplicationFrom.ts"


// 提交志愿者申请
export function submitVolunteerApplication(data: VolunteerApplicationDto) {
    return request.post("/volunteer/apply", data)
}