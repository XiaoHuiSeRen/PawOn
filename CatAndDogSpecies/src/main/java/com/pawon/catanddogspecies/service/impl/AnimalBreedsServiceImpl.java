package com.pawon.catanddogspecies.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.catanddogspecies.domain.AnimalBreeds;
import com.pawon.catanddogspecies.mapper.AnimalBreedsMapper;
import com.pawon.catanddogspecies.service.IAnimalBreedsService;

import org.springframework.stereotype.Service;

/**
 * <p>
 * 动物品种表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-09
 */
@Service
public class AnimalBreedsServiceImpl extends ServiceImpl<AnimalBreedsMapper, AnimalBreeds> implements IAnimalBreedsService {

}
