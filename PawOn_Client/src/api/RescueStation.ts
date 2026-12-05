import request from "@/Utils/request.ts"

// 创建申请
export function submitRescueApplicationCreate(fd: FormData) {
    return request.post("/rescue/create", fd)
}

// 加入申请
export function submitRescueApplicationJoin(fd: FormData) {
    return request.post("/rescue/join", fd)
}