package com.pawon.aid.domain.dto;

import com.pawon.common.domain.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ReportListQueryDto extends PageQuery {

    private Integer status;

}
