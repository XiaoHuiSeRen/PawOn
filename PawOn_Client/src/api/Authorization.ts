import request from "@/Utils/request.ts"
import type {LoginDto, ModifyPassword, UpdateUserDto, UserVo} from "@/types/Login.ts";


const BASE_URL = "/auth/"

// 登录
export function loginOrRegister(dto: LoginDto) {
    return request.post(BASE_URL + "login", dto)
}

// 获取验证码
export function getCode() {
    return request.get(BASE_URL + "getCode")
}

// 获取用户信息
export function getUserInfo(): Promise<UserVo> {
    return request.get(BASE_URL + "getUserInfo")
}

// 更新用户信息
export function updateUser(date: UpdateUserDto) {
    return request.post(BASE_URL + "update", date)
}

// 忘记密码
export function modifyPassword(date: ModifyPassword) {
    return request.post(BASE_URL + "modifyPassword", date)
}