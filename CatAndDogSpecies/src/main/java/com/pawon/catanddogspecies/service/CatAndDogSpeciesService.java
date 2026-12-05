package com.pawon.catanddogspecies.service;

import com.pawon.catanddogspecies.domain.vo.CatAndDogSpeciesVo;
import com.pawon.common.domain.PageQuery;

import java.util.List;


public interface CatAndDogSpeciesService {
    List<CatAndDogSpeciesVo> getSpecies(PageQuery pageQuery);

    List<CatAndDogSpeciesVo> getSpeciesByName(String name);
}
