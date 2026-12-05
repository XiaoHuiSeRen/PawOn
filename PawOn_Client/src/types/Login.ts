// 验证码
export interface CodeVo {
    id: string
    code: string
}

// 登录
export interface LoginDto extends CodeVo {
    phone: string;
    password: string;
    type?: string;
}

// 用户信息
export interface UserVo {
    id: string;
    username: string;
    nickname: string;
    email: string;
    phone: string;
    status: number
}

// 更新用户信息
export interface UpdateUserDto {
    nickname: string;
    phone: string;
    email: string;
}

// 修改密码
export interface ModifyPassword {
    phone: string;
    id: string;
    type: string;
    code: string;
    password: string;
}

