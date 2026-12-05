package com.pawon.sponsor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pawon.common.domain.PageQuery;
import com.pawon.sponsor.domain.SponsorApplication;
import com.pawon.sponsor.domain.SponsorOrder;
import com.pawon.sponsor.domain.dto.SponsorApplicationDto;
import com.pawon.sponsor.domain.dto.SponsorOrderDto;
import com.pawon.sponsor.domain.vo.SponsorApplicationVo;
import com.pawon.sponsor.mapper.SponsorApplicationMapper;
import com.pawon.sponsor.service.ISponsorApplicationService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.sponsor.service.ISponsorOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 助养申请表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Service
public class SponsorApplicationServiceImpl extends ServiceImpl<SponsorApplicationMapper, SponsorApplication> implements ISponsorApplicationService {

    @Autowired
    private ISponsorOrderService sponsorOrderService;

    @Override
    public void submitSponsorApplication(SponsorApplicationDto dto) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        SponsorApplication sponsorApplication = new SponsorApplication();
        sponsorApplication.setUserId(Long.parseLong(id));
        sponsorApplication.setPlan(dto.getPlan());
        sponsorApplication.setAnimalIds(dto.getAnimalIds().toString());
        sponsorApplication.setApplicantName(dto.getName());
        sponsorApplication.setPhone(dto.getPhone());
        sponsorApplication.setWechat(dto.getWechat());
        sponsorApplication.setMessage(dto.getMessage());
        sponsorApplication.setTotalAmount(dto.getTotalAmount());

        save(sponsorApplication);
    }

    @Override
    public List<SponsorApplicationVo> getSponsorApplicationList(PageQuery page) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        Page<SponsorApplication> sponsorApplicationPage = new Page<>(page.getPageNum(), page.getPageSize());

        List<SponsorApplication> sponsorApplications = list(sponsorApplicationPage, new LambdaQueryWrapper<SponsorApplication>()
                .eq(SponsorApplication::getUserId, Long.parseLong(id))
        );

        if (sponsorApplications.isEmpty()) return List.of();

        // 查询申请的支付状态
        List<Long> applicationIds = sponsorApplications.stream().map(SponsorApplication::getId).toList();
        Map<Long, String> collect = sponsorOrderService.list(new LambdaQueryWrapper<SponsorOrder>()
                .in(SponsorOrder::getApplicationId, applicationIds)
        ).stream().collect(Collectors.toMap(SponsorOrder::getApplicationId, SponsorOrder::getPaymentStatus, (existing, replacement) -> existing));

        List<SponsorApplicationVo> sponsorApplicationVos = sponsorApplications.stream().map(sponsorApplication -> {
            SponsorApplicationVo vo = new SponsorApplicationVo();
            BeanUtil.copyProperties(sponsorApplication, vo);
            vo.setIsPay(collect.get(sponsorApplication.getId()));
            return vo;
        }).toList();

        if (sponsorApplicationVos.isEmpty()) return List.of();

        return sponsorApplicationVos;
    }

    @Override
    public String createOrder(SponsorOrderDto dto) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        // 构建订单
        SponsorOrder order = new SponsorOrder();
        order.setOrderNo(IdUtil.simpleUUID());
        order.setUserId(Long.parseLong(id));
        order.setApplicationId(dto.getApplicationId());
        order.setPlan(dto.getPlan());
        order.setAnimalIds(dto.getAnimalIds().toString());
        order.setAmount(dto.getTotalAmount());

        sponsorOrderService.save(order);
        return order.getOrderNo();
    }
}
