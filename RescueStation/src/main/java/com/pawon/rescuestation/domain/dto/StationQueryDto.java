package com.pawon.rescuestation.domain.dto;

import com.pawon.common.domain.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Data
public class StationQueryDto extends PageQuery {
    private String name;
    private String city;
    private String status;
    private String type;
}
