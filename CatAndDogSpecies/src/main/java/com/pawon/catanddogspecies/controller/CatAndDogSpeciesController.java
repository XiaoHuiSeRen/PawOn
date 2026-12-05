package com.pawon.catanddogspecies.controller;

import com.pawon.catanddogspecies.domain.AnimalBreeds;
import com.pawon.catanddogspecies.domain.vo.CatAndDogSpeciesVo;
import com.pawon.catanddogspecies.service.CatAndDogSpeciesService;
import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/species")
@Tag(name = "猫犬种类百科")
public class CatAndDogSpeciesController {

    @Autowired
    private CatAndDogSpeciesService catAndDogSpeciesService;

    @Operation(summary = "获取猫犬种类信息")
    @GetMapping("/getSpecies")
    public Result<List<CatAndDogSpeciesVo>> getSpecies(
            @Parameter(description = "分页参数") PageQuery pageQuery
    ) {
        return Result.success(catAndDogSpeciesService.getSpecies(pageQuery));
    }

    @Operation(summary = "按照名称查询猫犬种类信息")
    @GetMapping("/getSpeciesByName")
    public Result< List<CatAndDogSpeciesVo>> getSpeciesByName(
            @Parameter(description = "名称")
            @RequestParam String name
    ) {
        return Result.success(catAndDogSpeciesService.getSpeciesByName(name));
    }
}
