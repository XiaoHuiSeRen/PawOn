package com.pawon.sponsor.service;

import com.pawon.common.domain.PageQuery;
import com.pawon.sponsor.domain.SponsorApplication;
import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.sponsor.domain.dto.SponsorApplicationDto;
import com.pawon.sponsor.domain.dto.SponsorOrderDto;
import com.pawon.sponsor.domain.vo.SponsorApplicationVo;

import java.util.List;

/**
 * <p>
 * 助养申请表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
public interface ISponsorApplicationService extends IService<SponsorApplication> {

    void submitSponsorApplication(SponsorApplicationDto dto);

    List<SponsorApplicationVo> getSponsorApplicationList(PageQuery page);

    String createOrder(SponsorOrderDto dto);
}
