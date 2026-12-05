package com.pawon.sponsor.domain.vo;

import com.pawon.sponsor.domain.SponsorApplication;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SponsorApplicationVo extends SponsorApplication {

    private String isPay;

}
