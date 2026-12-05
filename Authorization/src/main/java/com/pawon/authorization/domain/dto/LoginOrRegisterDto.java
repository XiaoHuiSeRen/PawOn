package com.pawon.authorization.domain.dto;

import lombok.Data;

@Data
public class LoginOrRegisterDto {
    private String phone;
    private String password;

    // 登录来源标识
    private String type;

    // 验证码
    private String id;
    private String code;
}
