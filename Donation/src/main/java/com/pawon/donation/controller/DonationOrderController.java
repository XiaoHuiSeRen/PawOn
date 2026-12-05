package com.pawon.donation.controller;


import com.pawon.common.domain.Result;
import com.pawon.donation.domain.DonationOrder;
import com.pawon.donation.domain.dto.DonationOrderDto;
import com.pawon.donation.domain.dto.DonationOrderListDto;
import com.pawon.donation.domain.vo.DonationCardData;
import com.pawon.donation.domain.vo.DonationOrderVo;
import com.pawon.donation.service.IDonationOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.simpleframework.xml.Path;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 捐赠订单表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@RestController
@RequestMapping("/donation")
@Tag(name = "捐赠相关接口")
public class DonationOrderController {

    @Autowired
    private IDonationOrderService donationOrderService;

    @Operation(summary = "创建捐赠订单")
    @PostMapping("/create")
    public Result<String> createDonationOrder(
            @Parameter(description = "捐赠订单信息")
            @RequestBody DonationOrderDto dto
    ) {
        return Result.success(donationOrderService.createDonationOrder(dto));
    }

    @Operation(summary = "捐赠记录顶部数据卡片")
    @GetMapping("/card")
    public Result<DonationCardData> getDonationOrderCardData(
            @Parameter(description = "来源为救助站时 该参数为救助站id") @RequestParam Long id
    ) {
        return Result.success(donationOrderService.getDonationOrderCardData(id));
    }

    @Operation(summary = "获取捐赠订单列表")
    @GetMapping("/list")
    public Result<List<DonationOrderVo.DonationOrderListVo>> getDonationOrderList(
            @Parameter(description = "查询参数") DonationOrderListDto dto
    ) {
        return Result.success(donationOrderService.getDonationOrderList(dto));
    }

    @Operation(summary = "获取捐赠订单详情")
    @GetMapping("/detail/{id}")
    public Result<DonationOrderVo.DonationOrderListVo> getDonationOrderDetail(
            @Parameter(description = "捐赠订单ID") @PathVariable Long id
    ) {
        return Result.success(donationOrderService.getDonationOrderDetail(id));
    }

    @Operation(summary = "获取捐赠总额")
    @GetMapping("/total")
    public Result<BigDecimal> getDonationOrderTotal(
            @Parameter(description = "救助站id") @RequestParam Long id
    ) {
        return Result.success(donationOrderService.getDonationOrderTotal(id));
    }


}
