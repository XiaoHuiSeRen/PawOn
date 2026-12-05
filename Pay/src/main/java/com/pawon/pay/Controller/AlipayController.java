package com.pawon.pay.Controller;

import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.Result;
import com.pawon.pay.domain.PayOrder;
import com.pawon.pay.domain.dto.AlipayOrderDto;
import com.pawon.pay.domain.vo.PayResultVo;
import com.pawon.pay.service.IPayOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pay")
@Tag(name = "支付相关接口")
public class AlipayController {

    @Autowired
    private IPayOrderService payService;

    /**
     * 创建支付
     */
    @Operation(summary = "创建支付")
    @PostMapping("/create")
    public Result<PayResultVo> create(
            @RequestBody AlipayOrderDto dto
    ) throws Exception {
        return Result.success(payService.createPay(dto));
    }

    /**
     * 查询支付状态
     */
    @Operation(summary = "查询支付状态")
    @GetMapping("/query/{outTradeNo}")
    public Result<String> query(
            @PathVariable String outTradeNo
    ) throws Exception {
        return Result.success(payService.queryStatus(outTradeNo));
    }

    /**
     * 支付宝异步回调
     */
    @Operation(summary = "支付宝异步回调")
    @PostMapping("/notify")
    public Result<String> alipayNotify(HttpServletRequest request) {
        try {
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < values.length; i++) {
                    sb.append(i == values.length - 1 ? values[i] : values[i] + ",");
                }
                params.put(name, sb.toString());
            }

            boolean ok = payService.handleNotify(params);
            return Result.success(ok ? "success" : "fail");
        } catch (Exception e) {
            return Result.error("fail");
        }
    }

    @Operation(summary = "获取所有订单")
    @GetMapping("/all")
    public Result<List<PayOrder>> getAllOrders(
            @Parameter(description = "分页参数") PageQuery pageQuery
            ) {
        return Result.success(payService.getAllOrders(pageQuery));
    }
}