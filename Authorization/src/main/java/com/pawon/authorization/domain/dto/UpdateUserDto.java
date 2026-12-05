package com.pawon.authorization.domain.dto;

import lombok.Data;

@Data
public class UpdateUserDto {

    private String nickname;
    private String phone;
    private String email;
}
