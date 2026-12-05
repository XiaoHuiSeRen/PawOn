package com.pawon.sponsor.tasks;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pawon.pay.Utils.AliPayUtil;
import com.pawon.pay.domain.PayOrder;
import com.pawon.pay.service.IPayOrderService;
import com.pawon.sponsor.domain.SponsorOrder;
import com.pawon.sponsor.service.ISponsorOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component("SponsorPayCompensateTask")
@Slf4j
public class PayCompensateTask {

    @Autowired
    private IPayOrderService payOrderService;

    @Autowired
    private ISponsorOrderService sponsorOrderService;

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

        sponsorOrderService.update(new LambdaUpdateWrapper<SponsorOrder>()
                .in(!outTradeNos.isEmpty(),SponsorOrder::getOrderNo, outTradeNos)
                .eq(SponsorOrder::getPaymentStatus, "unpaid")
                .set(SponsorOrder::getPaymentStatus, "paid")
                .set(SponsorOrder::getPaidAt, LocalDateTime.now())
        );

        log.info("[助养] [{}] 订单状态更新完成, {}条记录更新", LocalDateTime.now().format(formatter), outTradeNos.size());
    }
}
