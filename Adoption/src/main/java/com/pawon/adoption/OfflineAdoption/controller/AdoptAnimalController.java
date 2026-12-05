package com.pawon.adoption.OfflineAdoption.controller;

import com.pawon.adoption.OfflineAdoption.domain.dto.AnimalListQueryDto;
import com.pawon.adoption.OfflineAdoption.domain.dto.RegisteredAnimalsDto;
import com.pawon.adoption.OfflineAdoption.domain.vo.*;
import com.pawon.adoption.OfflineAdoption.service.IAdoptAnimalService;
import com.pawon.common.Constants.CommonConstants;
import com.pawon.common.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 待领养动物表 前端控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-16
 */
@RestController
@RequestMapping("/adoption")
@Tag(name = "领养有关操作")
public class AdoptAnimalController {

    @Autowired
    private IAdoptAnimalService adoptAnimalService;

    @Operation(summary = "获取所有种类")
    @GetMapping("/getBreeds")
    public Result<Set<String>> getBreeds(
            @Parameter(description = "来源为救助站端时 该参数为救助站id") @RequestParam(required = false) Long id
    ) {
        return Result.success(adoptAnimalService.getBreeds(id));
    }

    @Operation(summary = "获取待领养的动物信息")
    @GetMapping("/getAnimals")
    public Result<List<AnimalListItemVO>> getAnimals(
            @Parameter(description = "查询参数") AnimalListQueryDto dto
    ) {
        return Result.success(adoptAnimalService.getAnimals(dto));
    }

    @Operation(summary = "根据id获取待领养的动物信息")
    @GetMapping("/detail/{id}")
    public Result<AdoptionAnimalDetailVO> getAnimalDetail(
            @Parameter(description = "动物ID")
            @PathVariable Long id
    ) {
        return Result.success(adoptAnimalService.getAnimalDetail(id));
    }

    @Operation(summary = "获取待领养动物数")
    @GetMapping("/getTotalAnimals")
    public Result<Long> getTotalAnimals(
            @Parameter(description = "来源") @RequestParam(required = false) String source,
            @Parameter(description = "来源为救助站端时 该参数为救助站id") @RequestParam(required = false) Long id
    ) {
        return Result.success(adoptAnimalService.getTotalAnimals(source, id));
    }

    @Operation(summary = "获取本月领养数量")
    @GetMapping("/getMonthlyAdoptionCount")
    public Result<Long> getMonthlyAdoptionCount(
            @Parameter(description = "来源") @RequestParam(required = false) String source,
            @Parameter(description = "来源为救助站端时 该参数为救助站id") @RequestParam(required = false) Long id
    ) {
        return Result.success(adoptAnimalService.getMonthlyAdoptionCount(source, id));
    }

    @Operation(summary = "获取救助趋势")
    @GetMapping("/getTrend/{period}")
    public Result<TrendVo> getTrend(
            @Parameter(description = "时间段") @PathVariable String period,
            @Parameter(description = "来源为救助站端时 该参数为救助站id") @RequestParam(required = false) Long stationId
    ) {
        return Result.success(adoptAnimalService.getTrend(period, stationId));
    }

    @Operation(summary = "动物种类统计")
    @GetMapping("/getAnimalStatistics")
    public Result<List<SpeciesDistributionVo>> getAnimalStatistics(
            @Parameter(description = "来源为救助站端时 该参数为救助站id") @RequestParam(required = false) Long id
    ) {
        return Result.success(adoptAnimalService.getAnimalStatistics(id));
    }

    @Operation(summary = "获取动物概览数据卡片")
    @GetMapping("/getAnimalOverviewDataCard")
    public Result<AnimalOverviewDataCardVo> getAnimalOverviewDataCard(
            @Parameter(description = "来源为救助站端时 该参数为救助站id") @RequestParam(required = false) Long id
    ) {
        return Result.success(adoptAnimalService.getAnimalOverviewDataCard(id));
    }

    @Operation(summary = "获取所有在册动物信息")
    @GetMapping("/getRegisteredAnimals")
    public Result<List<AnimalListItemVO>> getRegisteredAnimals(
            @Parameter(description = "查询参数") RegisteredAnimalsDto dto
    ) {
        return Result.success(adoptAnimalService.getRegisteredAnimals(dto));
    }

    @Operation(summary = "编辑在册动物信息")
    @PostMapping("/editRegisteredAnimal")
    public Result<String> editRegisteredAnimal(
            @Parameter(description = "在册动物信息")
            @RequestBody AdoptionAnimalDetailVO info
    ) {
        adoptAnimalService.editRegisteredAnimal(info);
        return Result.success("修改成功");
    }
}
