package com.pawon.pay.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.common.domain.PageQuery;
import com.pawon.pay.domain.PayOrder;
import com.pawon.pay.domain.dto.AlipayOrderDto;
import com.pawon.pay.domain.vo.PayResultVo;

import java.util.List;


/**
 * <p>
 * 支付订单表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
public interface IPayOrderService extends IService<PayOrder> {

    /**
     * 创建支付，返回二维码
     */
    PayResultVo createPay(AlipayOrderDto dto) throws Exception;

    /**
     * 查询支付状态
     */
    String queryStatus(String outTradeNo) throws Exception;

    /**
     * 标记支付成功（回调时调用）
     */
    void markPaid(String outTradeNo, String tradeNo);

    /**
     * 处理支付回调
     */
    boolean handleNotify(java.util.Map<String, String> params) throws Exception;

    List<PayOrder> getAllOrders(PageQuery pageQuery);
}
