package com.pawon.adoption.OfflineAdoption.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.adoption.OfflineAdoption.domain.AdoptAnimal;
import com.pawon.adoption.OfflineAdoption.domain.dto.RegisteredAnimalsDto;
import com.pawon.adoption.OfflineAdoption.domain.dto.AnimalListQueryDto;
import com.pawon.adoption.OfflineAdoption.domain.vo.*;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 待领养动物表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-16
 */
public interface IAdoptAnimalService extends IService<AdoptAnimal> {

    Set<String> getBreeds(Long id);

    List<AnimalListItemVO> getAnimals(AnimalListQueryDto dto);

    AdoptionAnimalDetailVO getAnimalDetail(Long id);

    Long getTotalAnimals(String source, Long id);

    Long getMonthlyAdoptionCount(String source, Long id);

    TrendVo getTrend(String period,Long stationId);

    List<SpeciesDistributionVo> getAnimalStatistics(Long id);

    AnimalOverviewDataCardVo getAnimalOverviewDataCard(Long id);

    List<AnimalListItemVO> getRegisteredAnimals(RegisteredAnimalsDto dto);

    void editRegisteredAnimal(AdoptionAnimalDetailVO info);
}
