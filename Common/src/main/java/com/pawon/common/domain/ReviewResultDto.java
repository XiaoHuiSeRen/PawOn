package com.pawon.common.domain;

import lombok.Data;

// 申请审核统一请求体
@Data
public class ReviewResultDto {
    /** 审请id */
    private Long id;
    /** 审核结果 */
    private String status;
    /** 审核备注 */
    private String remark;
}
