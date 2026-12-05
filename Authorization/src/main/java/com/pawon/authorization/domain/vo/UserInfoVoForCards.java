package com.pawon.authorization.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoVoForCards {
    private Long totalUserCount;
    private Long activeUserCount;
    private Long disabledUserCount;
}