package com.pawon.authorization.domain.dto;

import com.pawon.common.domain.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class UserListQueryDto extends PageQuery {
    private String nickname;
    private String phone;
    private String status;
}
