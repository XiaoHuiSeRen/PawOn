import request from "@/Utils/request.ts"
import type {
    AcceptTask, CancelTask,
    TaskVo, VerifySignOut,
    VolunteerUserInfoVo,
    VolunteerUserListQuery
} from "@/types/VolunteerSide.ts";

const BASE_URL = "/volunteerTask"

// 获取账户信息
export function getAccountInfo(): Promise<VolunteerUserInfoVo> {
    return request.get(BASE_URL + "/user/info")
}

// 获取任务列表
export function getTaskList(data: VolunteerUserListQuery): Promise<TaskVo[]> {
    return request.get(BASE_URL + "/task/list", {params: data})
}

// 获取任务详情
export function getTaskDetail(id: number): Promise<TaskVo> {
    return request.get(BASE_URL + `/task/detail/${id}`)
}

// 接取任务
export function acceptTask(data: AcceptTask): Promise<string> {
    return request.post(BASE_URL + `/task/take`, data)
}

// 取消接取任务
export function cancelAcceptTask(data: CancelTask): Promise<string> {
    return request.post(BASE_URL + `/task/cancel`, data)
}

// 获取已接任务列表
export function getAcceptedTaskList(): Promise<TaskVo[]> {
    return request.get(BASE_URL + "/task/taken/list")
}

// 到达打卡
export function arriveTask(id: number): Promise<string> {
    return request.post(BASE_URL + `/task/arrive`, {id})
}

// 校验签退码
export function checkCheckOutCode(data: VerifySignOut): Promise<string> {
    return request.post(BASE_URL + `/task/verifySignOut`, data)
}

