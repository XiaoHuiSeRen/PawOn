package com.pawon.donation.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.donation.domain.DonationOrder;
import com.pawon.donation.domain.dto.DonationOrderDto;
import com.pawon.donation.domain.dto.DonationOrderListDto;
import com.pawon.donation.domain.vo.DonationCardData;
import com.pawon.donation.domain.vo.DonationOrderVo;

import java.math.BigDecimal;
import java.util.List;


/**
 * <p>
 * 捐赠订单表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
public interface IDonationOrderService extends IService<DonationOrder> {

    String createDonationOrder(DonationOrderDto dto);

    DonationCardData getDonationOrderCardData(Long id);

    List<DonationOrderVo.DonationOrderListVo> getDonationOrderList(DonationOrderListDto dto);

    DonationOrderVo.DonationOrderListVo getDonationOrderDetail(Long id);

    BigDecimal getDonationOrderTotal(Long id);
}
