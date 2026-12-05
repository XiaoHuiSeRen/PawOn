package com.pawon.authorization.domain.enums;

import lombok.Getter;

/**
 * 角色枚举 同时作为登录来源标识
 */

@Getter
public enum Roles {

    PLATFORM_ADMIN(1, "ROLE_ADMIN"),
    STATION_ADMIN(2, "ROLE_MANAGER"),
    NORMAL_USER(3, "ROLE_USER"),
    VOLUNTEER(4, "VOLUNTEER");

    private final long id;
    private final String description;

    Roles(long id, String description) {
        this.id = id;
        this.description = description;
    }
}
