import request from "@/Utils/request.ts"

// 提交表单数据
export function submitFromData(fd: FormData) {
    return request.post('/report/submit', fd)
}