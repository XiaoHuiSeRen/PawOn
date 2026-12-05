package com.pawon.sponsor.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.sponsor.domain.SponsorPlan;
import com.pawon.sponsor.domain.vo.SponsorPlanVO;

import java.util.List;


/**
 * <p>
 * 助养方案表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
public interface ISponsorPlanService extends IService<SponsorPlan> {

    List<SponsorPlanVO> getSponsorPlanList();

}
