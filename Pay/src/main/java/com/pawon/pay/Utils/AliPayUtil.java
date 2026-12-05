package com.pawon.pay.Utils;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import com.pawon.pay.domain.dto.AlipayOrderDto;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class AliPayUtil {

    private AlipayClient client;

    @Value("${AliPay.app-id}")
    private String appId;

    @Value("${AliPay.private-key}")
    private String privateKey;

    @Value("${AliPay.public-key}")
    private String publicKey;

    @Value("${AliPay.server-url}")
    private String serverUrl;

    @Value("${AliPay.notify-url}")
    private String notifyUrl;

    @PostConstruct
    public void init() throws AlipayApiException {
        AlipayConfig config = new AlipayConfig();
        config.setServerUrl(serverUrl);
        config.setAppId(appId);
        config.setPrivateKey(privateKey);
        config.setAlipayPublicKey(publicKey);
        config.setFormat("json");
        config.setCharset("UTF-8");
        config.setSignType("RSA2");

        this.client = new DefaultAlipayClient(config);
        log.info("支付宝客户端初始化完成，APPID = {}", appId);
    }

    /**
     * 扫码支付（当面付预下单）
     *
     * @return 二维码图片 base64（data:image/png;base64,xxx）
     */
    public String preCreate(AlipayOrderDto dto) throws AlipayApiException {
        AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
        request.setNotifyUrl(notifyUrl);

        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", dto.getOutTradeNo());
        bizContent.put("total_amount", dto.getTotalAmount().toString());
        bizContent.put("subject", dto.getSubject());
        bizContent.put("timeout_express", "30m");
        request.setBizContent(bizContent.toString());

        AlipayTradePrecreateResponse response = client.execute(request);

        if (!response.isSuccess()) {
            throw new AlipayApiException("创建支付宝订单失败：" + response.getSubMsg());
        }

        return QrCodeUtil.toBase64(response.getQrCode(), 300);
    }

    /**
     * 查询订单状态
     */
    public String queryByOutTradeNo(String outTradeNo) throws AlipayApiException {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();

        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", outTradeNo);
        request.setBizContent(bizContent.toString());

        String body = client.execute(request).getBody();
        log.info("查询结果：{}", body);
        return body;
    }

    /**
     * 验证支付宝异步通知签名
     */
    public boolean verifyNotify(Map<String, String> params) throws AlipayApiException {
        boolean signVerified = AlipaySignature.rsaCheckV1(
                params,
                publicKey,
                "UTF-8",
                "RSA2"
        );
        log.info("验签结果：{}", signVerified);
        return signVerified;
    }
}