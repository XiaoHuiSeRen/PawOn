package com.pawon.sponsor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.sponsor.domain.SponsorPlan;
import com.pawon.sponsor.domain.vo.SponsorPlanVO;
import com.pawon.sponsor.mapper.SponsorPlanMapper;
import com.pawon.sponsor.service.ISponsorPlanService;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 助养方案表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Service
public class SponsorPlanServiceImpl extends ServiceImpl<SponsorPlanMapper, SponsorPlan> implements ISponsorPlanService {

    @Override
    public List<SponsorPlanVO> getSponsorPlanList() {

        List<SponsorPlanVO> vos = list().stream().map(sponsorPlan -> {
            SponsorPlanVO vo = new SponsorPlanVO();
            BeanUtil.copyProperties(sponsorPlan, vo);
            return vo;
        }).toList();

        if (vos.isEmpty())
            return List.of();

        return vos;
    }
}
