package com.pawon.donation.tasks;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pawon.donation.domain.DonationOrder;
import com.pawon.donation.service.IDonationOrderService;
import com.pawon.pay.Utils.AliPayUtil;
import com.pawon.pay.domain.PayOrder;
import com.pawon.pay.service.IPayOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component("DonationPayCompensateTask")
@Slf4j
public class PayCompensateTask {

    @Autowired
    private IPayOrderService payOrderService;

    @Autowired
    private IDonationOrderService donationOrderService;

    @Autowired
    private AliPayUtil aliPayUtil;

    @Scheduled(cron = "0 0/1 * * * ?")
    public void compensate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<PayOrder> paid = payOrderService.list(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getStatus, "paid")
                .lt(PayOrder::getCreatedAt, LocalDateTime.now().minusMinutes(2))
                .last("LIMIT 100"));

        List<String> outTradeNos = new ArrayList<>();
        for (PayOrder order : paid) {
            String outTradeNo = order.getOutTradeNo();
            outTradeNos.add(outTradeNo);
        }

        donationOrderService.update(new LambdaUpdateWrapper<DonationOrder>()
                .in(!outTradeNos.isEmpty(),DonationOrder::getOrderNo, outTradeNos)
                .eq(DonationOrder::getPaymentStatus, "unpaid")
                .set(DonationOrder::getPaymentStatus, "paid")
                .set(DonationOrder::getPaidAt, LocalDateTime.now())
        );

        log.info("[捐赠] [{}] 订单状态更新完成, {} 条记录更新", LocalDateTime.now().format(formatter), outTradeNos.size());
    }
}
