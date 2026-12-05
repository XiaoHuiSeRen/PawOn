package com.pawon.pay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.common.domain.PageQuery;
import com.pawon.pay.Utils.AliPayUtil;
import com.pawon.pay.domain.PayOrder;
import com.pawon.pay.domain.dto.AlipayOrderDto;
import com.pawon.pay.domain.vo.PayResultVo;
import com.pawon.pay.mapper.PayOrderMapper;
import com.pawon.pay.service.IPayOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 支付订单表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Service
public class PayOrderServiceImpl extends ServiceImpl<PayOrderMapper, PayOrder> implements IPayOrderService {

    @Autowired
    private AliPayUtil aliPayUtil;

    @Override
    public PayResultVo createPay(AlipayOrderDto dto) throws Exception {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        // 保存支付记录
        PayOrder order = new PayOrder();
        order.setOutTradeNo(dto.getOutTradeNo());
        order.setUserId(Long.parseLong(id));
        order.setAmount(dto.getTotalAmount());
        order.setSubject(dto.getSubject());
        order.setChannel(dto.getChannel());
        order.setStatus("unpaid");
        save(order);

        // 调支付宝下单，拿二维码 base64
        AlipayOrderDto info = new AlipayOrderDto();
        info.setOutTradeNo(dto.getOutTradeNo());
        info.setTotalAmount(dto.getTotalAmount());
        info.setSubject(dto.getSubject());
        String qrCodeBase64 = aliPayUtil.preCreate(info);

        // 更新二维码链接
        order.setQrCode(qrCodeBase64);
        updateById(order);

        // 返回
        PayResultVo vo = new PayResultVo();
        vo.setOutTradeNo(dto.getOutTradeNo());
        vo.setQrCodeUrl(qrCodeBase64);
        vo.setStatus("unpaid");
        return vo;
    }

    @Override
    public String queryStatus(String outTradeNo) throws Exception {
        // 先查本地
        PayOrder order = getOne(new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getOutTradeNo, outTradeNo));
        if (order == null) {
            return null;
        }
        // 已支付直接返回
        if ("paid".equals(order.getStatus())) {
            return "paid";
        }
        // 否则查支付宝
        String body = aliPayUtil.queryByOutTradeNo(outTradeNo);
        // 解析 body 里的 trade_status
        if (body != null && body.contains("TRADE_SUCCESS")) {
            markPaid(outTradeNo, null);
            return "paid";
        }
        return "unpaid";
    }

    @Override
    public void markPaid(String outTradeNo, String tradeNo) {
        PayOrder order = getOne(new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getOutTradeNo, outTradeNo));
        if (order == null) {
            return;
        }
        if ("paid".equals(order.getStatus())) {
            return;
        }
        order.setStatus("paid");
        order.setTradeNo(tradeNo);
        order.setPaidAt(LocalDateTime.now());
        updateById(order);
    }

    @Override
    public boolean handleNotify(Map<String, String> params) throws Exception {
        // 验签
        boolean verified = aliPayUtil.verifyNotify(params);
        if (!verified) {
            log.warn("验签失败");
            return false;
        }

        // 取参数
        String outTradeNo = params.get("out_trade_no");
        String tradeStatus = params.get("trade_status");
        String tradeNo = params.get("trade_no");

        // 判断支付成功
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            markPaid(outTradeNo, tradeNo);

            update(new LambdaUpdateWrapper<PayOrder>()
                    .eq(PayOrder::getOutTradeNo, outTradeNo)
                    .eq(PayOrder::getStatus, "unpaid")
                    .set(PayOrder::getStatus, "paid")
                    .set(PayOrder::getTradeNo, tradeNo)
                    .set(PayOrder::getPaidAt, LocalDateTime.now()));
        }
        return true;
    }

    @Override
    public List<PayOrder> getAllOrders(PageQuery pageQuery) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        Page<PayOrder> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());

        List<PayOrder> list = list(page, new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getUserId, id).orderByDesc(PayOrder::getCreatedAt));
        if (list.isEmpty()) return List.of();

        return list;
    }
}
