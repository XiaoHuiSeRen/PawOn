package com.pawon.authorization.domain.dto;

import lombok.Data;

@Data
public class ModifyPasswordDto {
    private String phone;
    private String id;
    private String code;
    private String password;
    private String type;
}
