package com.pawon.donation.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.donation.domain.DonationOrder;
import com.pawon.donation.domain.dto.DonationOrderDto;
import com.pawon.donation.domain.dto.DonationOrderListDto;
import com.pawon.donation.domain.vo.DonationCardData;
import com.pawon.donation.domain.vo.DonationOrderVo;
import com.pawon.donation.mapper.DonationOrderMapper;
import com.pawon.donation.service.IDonationOrderService;

import com.pawon.rescuestation.domain.RescueStation;
import com.pawon.rescuestation.service.IRescueStationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 捐赠订单表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Slf4j
@Service
public class DonationOrderServiceImpl extends ServiceImpl<DonationOrderMapper, DonationOrder> implements IDonationOrderService {

    @Autowired
    private IRescueStationService rescueStationService;

    @Override
    public String createDonationOrder(DonationOrderDto dto) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        DonationOrder order = new DonationOrder();
        BeanUtil.copyProperties(dto, order);

        order.setOrderNo(IdUtil.simpleUUID());
        order.setUserId(Long.valueOf(id));
        order.setAnonymous(dto.getAnonymous());
        order.setDonorName(dto.getName());

        save(order);

        return order.getOrderNo();
    }

    @Override
    public DonationCardData getDonationOrderCardData(Long id) {
        // 捐赠总数
        Long totalDonationsCount = count(new LambdaQueryWrapper<DonationOrder>()
                .eq(id != null, DonationOrder::getStationId, id)
        );

        // 总金额
        BigDecimal paidAmount = list(new LambdaQueryWrapper<DonationOrder>()
                .eq(id != null, DonationOrder::getStationId, id)
                .eq(DonationOrder::getPaymentStatus, "paid")
                .select(DonationOrder::getAmount)
        ).stream().map(DonationOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        // 总捐赠人数
        Long totalDonationsUsersCount = list(new LambdaQueryWrapper<DonationOrder>()
                .eq(id != null, DonationOrder::getStationId, id)
                .eq(DonationOrder::getPaymentStatus, "paid")
                .select(DonationOrder::getUserId)
        ).stream().map(DonationOrder::getUserId).distinct().count();

        DonationCardData card = new DonationCardData();
        card.setTotalDonationsCount(totalDonationsCount);
        card.setTotalDonationsAmount(paidAmount);
        card.setTotalDonationsUsersCount(totalDonationsUsersCount);

        return card;
    }

    @Override
    public List<DonationOrderVo.DonationOrderListVo> getDonationOrderList(DonationOrderListDto dto) {
        Page<DonationOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        RescueStation rescueStationServiceOne = null;
        if (StrUtil.isNotBlank(dto.getReceiverStation())) {
            // 查询对应救助站
            rescueStationServiceOne = rescueStationService.getOne(new LambdaQueryWrapper<RescueStation>()
                    .like(StrUtil.isNotBlank(dto.getReceiverStation()), RescueStation::getName, dto.getReceiverStation())
            );
        }

        Long rescueStationServiceOneId = null;
        if (rescueStationServiceOne != null) {
            rescueStationServiceOneId = rescueStationServiceOne.getId();
        }

        List<DonationOrder> donationOrders = list(page, new LambdaQueryWrapper<DonationOrder>()
                .eq(rescueStationServiceOneId != null, DonationOrder::getStationId, rescueStationServiceOneId)
                .like(StrUtil.isNotBlank(dto.getDonor()), DonationOrder::getDonorName, dto.getDonor())
                .eq(StrUtil.isNotBlank(dto.getStatus()), DonationOrder::getPaymentStatus, dto.getStatus())
                .ge(dto.getStartTime() != null, DonationOrder::getCreatedAt, dto.getStartTime())
                .le(dto.getEndTime() != null, DonationOrder::getCreatedAt, dto.getEndTime())
                .eq(dto.getStationId() != null, DonationOrder::getStationId, dto.getStationId())
        );

        if (donationOrders.isEmpty()) return List.of();

        return donationOrders.stream().map(donationOrder -> {
            DonationOrderVo.DonationOrderListVo vo = new DonationOrderVo.DonationOrderListVo();
            BeanUtil.copyProperties(donationOrder, vo);
            vo.setStationName(rescueStationService.getById(donationOrder.getStationId()).getName());
            return vo;
        }).toList();
    }

    @Override
    public DonationOrderVo.DonationOrderListVo getDonationOrderDetail(Long id) {
        DonationOrder donationOrder = getById(id);

        RescueStation rescueStation = rescueStationService.getById(donationOrder.getStationId());

        DonationOrderVo.DonationOrderListVo vo = new DonationOrderVo.DonationOrderListVo();
        BeanUtil.copyProperties(donationOrder, vo);
        vo.setStationName(rescueStation.getName());

        return vo;

    }

    @Override
    public BigDecimal getDonationOrderTotal(Long id) {
        return list(new LambdaQueryWrapper<DonationOrder>()
                .eq(DonationOrder::getStationId, id)
        ).stream().map(DonationOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
