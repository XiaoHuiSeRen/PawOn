package com.pawon.catanddogspecies.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pawon.catanddogspecies.domain.AnimalBreeds;
import com.pawon.catanddogspecies.domain.BreedTags;
import com.pawon.catanddogspecies.domain.CareTips;
import com.pawon.catanddogspecies.domain.vo.CatAndDogSpeciesVo;
import com.pawon.catanddogspecies.mapper.CatAndDogSpeciesMapper;
import com.pawon.catanddogspecies.service.CatAndDogSpeciesService;
import com.pawon.catanddogspecies.service.IAnimalBreedsService;
import com.pawon.catanddogspecies.service.IBreedTagsService;
import com.pawon.catanddogspecies.service.ICareTipsService;
import com.pawon.common.domain.PageQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CatAndDogSpeciesImpl implements CatAndDogSpeciesService {

    @Autowired
    private IAnimalBreedsService animalBreedsService;

    @Autowired
    private IBreedTagsService breedTagsService;

    @Autowired
    private ICareTipsService careTipsService;

    @Override
    public List<CatAndDogSpeciesVo> getSpecies(PageQuery pageQuery) {
        int pageNum = pageQuery.getPageNum();
        int pageSize = pageQuery.getPageSize();
        List<AnimalBreeds> animalBreeds = animalBreedsService.page(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<AnimalBreeds>()
                        .eq(AnimalBreeds::getStatus, 1)
        ).getRecords();

        return getCatAndDogSpeciesVos(animalBreeds);
    }

    @Override
    public List<CatAndDogSpeciesVo> getSpeciesByName(String name) {
        List<AnimalBreeds> animalBreeds = animalBreedsService.list(new LambdaQueryWrapper<AnimalBreeds>()
                .likeRight(AnimalBreeds::getName, name)
                .eq(AnimalBreeds::getStatus, 1)
        );

        return getCatAndDogSpeciesVos(animalBreeds);
    }

    private List<CatAndDogSpeciesVo> getCatAndDogSpeciesVos(List<AnimalBreeds> animalBreeds) {
        if (animalBreeds.isEmpty()) return new ArrayList<>();

        Map<Integer, List<BreedTags>> breedTags = breedTagsService.list(
                new LambdaQueryWrapper<BreedTags>()
                        .in(BreedTags::getBreedId, animalBreeds.stream().map(AnimalBreeds::getId).collect(Collectors.toList()))
                        .select(BreedTags::getBreedId, BreedTags::getTagName)
        ).stream().collect(Collectors.groupingBy(BreedTags::getBreedId));

        Map<Integer, List<CareTips>> tips = careTipsService.list(
                new LambdaQueryWrapper<CareTips>()
                        .in(CareTips::getBreedId, animalBreeds.stream().map(AnimalBreeds::getId).collect(Collectors.toList()))
                        .select(CareTips::getBreedId, CareTips::getTipContent)
        ).stream().collect(Collectors.groupingBy(CareTips::getBreedId));

        List<CatAndDogSpeciesVo> catAndDogSpeciesVoList = new ArrayList<>(animalBreeds.size());
        for (AnimalBreeds animalBreed : animalBreeds) {
            CatAndDogSpeciesVo vo = new CatAndDogSpeciesVo();
            BeanUtil.copyProperties(animalBreed, vo, "tagName", "tipContent");

            Map<Integer, List<String>> tags = new HashMap<>();
            for (Map.Entry<Integer, List<BreedTags>> entry : breedTags.entrySet()) {
                Integer key = entry.getKey();
                List<BreedTags> value = entry.getValue();
                List<String> tagList = new ArrayList<>();
                for (BreedTags breedTag : value) {
                    tagList.add(breedTag.getTagName());
                    tags.put(key, tagList);
                }
            }

            Map<Integer, List<String>> tipContent = new HashMap<>();
            for (Map.Entry<Integer, List<CareTips>> entry : tips.entrySet()) {
                Integer key = entry.getKey();
                List<CareTips> value = entry.getValue();
                List<String> tipList = new ArrayList<>();
                for (CareTips careTip : value) {
                    tipList.add(careTip.getTipContent());
                    tipContent.put(key, tipList);
                }
            }

            vo.setTagName(tags.getOrDefault(animalBreed.getId(), new ArrayList<>()));
            vo.setTipContent(tipContent.getOrDefault(animalBreed.getId(), new ArrayList<>()));
            catAndDogSpeciesVoList.add(vo);

        }
        return catAndDogSpeciesVoList;
    }
}
