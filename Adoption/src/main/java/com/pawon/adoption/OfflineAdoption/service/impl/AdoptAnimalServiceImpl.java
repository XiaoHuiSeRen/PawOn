package com.pawon.adoption.OfflineAdoption.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.adoption.OfflineAdoption.domain.AdoptAnimal;
import com.pawon.adoption.OfflineAdoption.domain.AdoptionApplication;
import com.pawon.adoption.OfflineAdoption.domain.RescueStation;
import com.pawon.adoption.OfflineAdoption.domain.dto.AnimalListQueryDto;
import com.pawon.adoption.OfflineAdoption.domain.dto.RegisteredAnimalsDto;
import com.pawon.adoption.OfflineAdoption.domain.vo.*;
import com.pawon.adoption.OfflineAdoption.mapper.AdoptAnimalMapper;
import com.pawon.adoption.OfflineAdoption.service.IAdoptAnimalService;
import com.pawon.adoption.OfflineAdoption.service.IAdoptionApplicationService;
import com.pawon.adoption.OfflineAdoption.service.IRescueStationService;
import com.pawon.aid.domain.AnimalReport;
import com.pawon.aid.service.IAnimalReportService;
import com.pawon.common.Constants.CommonConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 待领养动物表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-16
 */
@Service
public class AdoptAnimalServiceImpl extends ServiceImpl<AdoptAnimalMapper, AdoptAnimal> implements IAdoptAnimalService {

    @Autowired
    private IRescueStationService rescueStationService;

    @Autowired
    private IAnimalReportService animalReportService;

    @Autowired
    private IAdoptionApplicationService adoptionApplicationService;

    @Autowired
    private AdoptAnimalMapper adoptAnimalMapper;

    @Override
    public Set<String> getBreeds(Long id) {
        return list(new LambdaQueryWrapper<AdoptAnimal>()
                .eq(id != null, AdoptAnimal::getStationId, id)
                .select(AdoptAnimal::getBreed))
                .stream().map(AdoptAnimal::getBreed).collect(Collectors.toSet()
                );
    }

    @Override
    public List<AnimalListItemVO> getAnimals(AnimalListQueryDto dto) {
        if (dto.getRegion() == null) {
            dto.setRegion(List.of("", "", ""));
        }

        List<String> region = dto.getRegion();
        String province = region.get(0);
        String city = region.get(1);
        String district = region.get(2);

        Page<AdoptAnimal> page = new Page<>(dto.getPage(), dto.getPageSize());
        List<AnimalListItemVO> vos = list(page, new LambdaQueryWrapper<AdoptAnimal>()
                .eq(AdoptAnimal::getStatus, "available")
                .eq(dto.getBreed() != null, AdoptAnimal::getBreed, dto.getBreed())
                .eq(dto.getGender() != null, AdoptAnimal::getGender, dto.getGender())
                .eq(dto.getAge() != null, AdoptAnimal::getAge, dto.getAge())
                .eq(province != null && !province.isEmpty(), AdoptAnimal::getProvince, province)
                .eq(city != null && !city.isEmpty(), AdoptAnimal::getCity, city)
                .eq(district != null && !district.isEmpty(), AdoptAnimal::getDistrict, district)
        ).stream().map(adoptAnimal -> {
            AnimalListItemVO animalListItemVO = new AnimalListItemVO();
            BeanUtil.copyProperties(adoptAnimal, animalListItemVO);
            return animalListItemVO;
        }).toList();

        return vos.isEmpty() ? List.of() : vos;
    }

    @Override
    public AdoptionAnimalDetailVO getAnimalDetail(Long id) {
        // 获取目标动物对象
        AdoptAnimal animal = getOne(new LambdaQueryWrapper<AdoptAnimal>().eq(AdoptAnimal::getId, id));
        if (animal == null) return null;

        // 获取动物所属救助站信息
        RescueStation station = rescueStationService.getOne(new LambdaQueryWrapper<RescueStation>().eq(RescueStation::getId, animal.getStationId()));
        if (station == null) return null;

        AdoptionAnimalDetailVO vo = new AdoptionAnimalDetailVO();
        BeanUtil.copyProperties(animal, vo);
        vo.setStationName(station.getName());
        return vo;
    }

    @Override
    public Long getTotalAnimals(String source, Long id) {
        // 获取状态为 available(待领养) 的动物
        if (CommonConstants.Station.equals(source)) {
            return count(new LambdaQueryWrapper<AdoptAnimal>()
                    .eq(AdoptAnimal::getStatus, "available")
                    .eq(AdoptAnimal::getStationId, id)
            );
        }

        return count(new LambdaQueryWrapper<AdoptAnimal>()
                .eq(AdoptAnimal::getStatus, "available")
        );
    }

    @Override
    public Long getMonthlyAdoptionCount(String source, Long id) {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1);
        LocalDateTime startOfNextMonth = startOfMonth.plusMonths(1).withDayOfMonth(1);

        if (CommonConstants.Station.equals(source))
            return adoptionApplicationService.count(new LambdaQueryWrapper<AdoptionApplication>()
                    .ge(AdoptionApplication::getUpdatedAt, startOfMonth)
                    .lt(AdoptionApplication::getUpdatedAt, startOfNextMonth)
                    .eq(AdoptionApplication::getStatus, "passed")
                    .eq(AdoptionApplication::getStationId, id)
            );

        return adoptionApplicationService.count(new LambdaQueryWrapper<AdoptionApplication>()
                .ge(AdoptionApplication::getUpdatedAt, startOfMonth)
                .lt(AdoptionApplication::getUpdatedAt, startOfNextMonth)
                .eq(AdoptionApplication::getStatus, "passed")
        );
    }

    @Override
    public TrendVo getTrend(String period, Long id) {
        TrendVo vo = new TrendVo();
        LocalDate today = LocalDate.now();

        if (period.equals("week")) {
            // 获取近一周
            vo.setPeriod("week");
            vo.setXAxis(List.of("周一", "周二", "周三", "周四", "周五", "周六", "周日"));

            // 本周一 00:00:00
            LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            // 下周一 00:00:00（左闭右开边界）
            LocalDateTime start = monday.atStartOfDay();
            LocalDateTime end = start.plusWeeks(1);

            // 领养记录
            List<AdoptionApplication> adoptedAnimals = adoptionApplicationService.list(new LambdaQueryWrapper<AdoptionApplication>()
                    .ge(AdoptionApplication::getUpdatedAt, start)
                    .lt(AdoptionApplication::getUpdatedAt, end)
                    .eq(id != null, AdoptionApplication::getStationId, id)
            );

            // 救助记录
            List<AnimalReport> reports = animalReportService.list(new LambdaQueryWrapper<AnimalReport>()
                    .ge(AnimalReport::getUpdatedAt, start)
                    .lt(AnimalReport::getUpdatedAt, end)
                    .eq(id != null, AnimalReport::getStationId, id)
            );

            int[] rescuedArr = new int[7];
            int[] adoptedArr = new int[7];

            for (AnimalReport a : reports) {
                int idx = a.getUpdatedAt().getDayOfWeek().getValue() - 1;
                rescuedArr[idx]++;
            }

            for (AdoptionApplication a : adoptedAnimals) {
                int idx = a.getUpdatedAt().getDayOfWeek().getValue() - 1;
                adoptedArr[idx]++;
            }

            List<Integer> rescued = new ArrayList<>(7);
            List<Integer> adopted = new ArrayList<>(7);
            for (int i = 0; i < 7; i++) {
                rescued.add(rescuedArr[i]);
                adopted.add(adoptedArr[i]);
            }

            vo.setRescued(rescued);
            vo.setAdopted(adopted);
        } else {
            // 近一个月
            vo.setPeriod("month");
            vo.setXAxis(List.of("第1周", "第2周", "第3周", "第4周"));

            // 本月第一天 00:00:00
            LocalDate firstDayOfMonth = today.withDayOfMonth(1);
            LocalDateTime start = firstDayOfMonth.atStartOfDay();
            // 下月第一天 00:00:00（左闭右开边界）
            LocalDateTime end = start.plusMonths(1);

            // 查询本月的领养记录
            List<AdoptionApplication> adoptions = adoptionApplicationService.list(
                    new LambdaQueryWrapper<AdoptionApplication>()
                            .ge(AdoptionApplication::getUpdatedAt, start)
                            .lt(AdoptionApplication::getUpdatedAt, end)
                            .eq(id != null, AdoptionApplication::getStationId, id)
            );

            // 查询本月的救助记录
            List<AnimalReport> reports = animalReportService.list(
                    new LambdaQueryWrapper<AnimalReport>()
                            .ge(AnimalReport::getUpdatedAt, start)
                            .lt(AnimalReport::getUpdatedAt, end)
                            .eq(id != null, AnimalReport::getStationId, id)
            );

            // 按本月第几周统计
            int[] rescuedArr = new int[4];
            int[] adoptedArr = new int[4];

            for (AnimalReport a : reports) {
                int week = getWeekOfMonth(a.getUpdatedAt().toLocalDate(), firstDayOfMonth);
                if (week >= 1 && week <= 4) {
                    rescuedArr[week - 1]++;
                }
            }
            for (AdoptionApplication a : adoptions) {
                int week = getWeekOfMonth(a.getUpdatedAt().toLocalDate(), firstDayOfMonth);
                if (week >= 1 && week <= 4) {
                    adoptedArr[week - 1]++;
                }
            }

            List<Integer> rescued = new ArrayList<>(4);
            List<Integer> adopted = new ArrayList<>(4);
            for (int i = 0; i < 4; i++) {
                rescued.add(rescuedArr[i]);
                adopted.add(adoptedArr[i]);
            }

            vo.setRescued(rescued);
            vo.setAdopted(adopted);
        }

        return vo;
    }

    /**
     * 计算某天是「本月第几周」（按 7 天为一周滚动计算，不依赖日历周）
     * 例：1~7 号 → 第1周，8~14 号 → 第2周，15~21 号 → 第3周，22 号及以后 → 第4周
     */
    private int getWeekOfMonth(LocalDate date, LocalDate firstDayOfMonth) {
        int day = date.getDayOfMonth();
        return (day - 1) / 7 + 1;
    }

    @Override
    public List<SpeciesDistributionVo> getAnimalStatistics(Long id) {

        QueryWrapper<AdoptAnimal> wrapper = new QueryWrapper<>();
        wrapper.select("animal_type AS animalType", "count(*) AS value");
        wrapper.groupBy("animal_type");
        wrapper.orderByDesc("value");

        if (id != null) {
            wrapper.eq("station_id", id);
        }

        List<Map<String, Object>> rows = adoptAnimalMapper.selectMaps(wrapper);

        List<SpeciesDistributionVo> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            SpeciesDistributionVo vo = new SpeciesDistributionVo();

            Object type = row.get("animalType");
            if (type == null) type = row.get("animaltype");
            if (type == null) type = row.get("ANIMALTYPE");

            Object cnt = row.get("value");
            if (cnt == null) cnt = row.get("VALUE");

            vo.setAnimalType(type != null ? type.toString() : "未知");
            vo.setValue(cnt != null ? ((Number) cnt).intValue() : 0);
            vo.setColor(randomHexColor());

            result.add(vo);
        }

        return result;
    }

    @Override
    public AnimalOverviewDataCardVo getAnimalOverviewDataCard(Long id) {
        // 获取动物总数
        Long totalAnimals = count(
                new LambdaQueryWrapper<AdoptAnimal>()
                        .eq(id != null, AdoptAnimal::getStationId, id)
        );

        // 获取待领养的动物数
        Long totalAvailable = count(new LambdaQueryWrapper<AdoptAnimal>()
                .eq(id != null, AdoptAnimal::getStationId, id)
                .eq(AdoptAnimal::getStatus, "available")
        );

        // 获取已领养的动物数
        Long totalAdopted = count(new LambdaQueryWrapper<AdoptAnimal>()
                .eq(id != null, AdoptAnimal::getStationId, id)
                .eq(AdoptAnimal::getStatus, "adopted")
        );

        // 获取领养审核中的动物数
        Long totalAdopting = count(new LambdaQueryWrapper<AdoptAnimal>()
                .eq(id != null, AdoptAnimal::getStationId, id)
                .eq(AdoptAnimal::getStatus, "reviewing")
        );

        AnimalOverviewDataCardVo vo = new AnimalOverviewDataCardVo();
        vo.setTotalAnimals(totalAnimals);
        vo.setTotalAvailable(totalAvailable);
        vo.setTotalAdopted(totalAdopted);
        vo.setTotalAdopting(totalAdopting);

        return vo;
    }

    @Override
    public List<AnimalListItemVO> getRegisteredAnimals(RegisteredAnimalsDto dto) {
        Page<AdoptAnimal> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<AnimalListItemVO> vos = list(page, new LambdaQueryWrapper<AdoptAnimal>()
                .like(dto.getName() != null, AdoptAnimal::getName, dto.getName())
                .eq(dto.getId() != 0L, AdoptAnimal::getId, dto.getId())
                .eq(dto.getBreed() != null, AdoptAnimal::getBreed, dto.getBreed())
                .eq(dto.getAnimalType() != null, AdoptAnimal::getAnimalType, dto.getAnimalType())
                .eq(dto.getStatus() != null, AdoptAnimal::getStatus, dto.getStatus())
                .eq(dto.getStationId() != null, AdoptAnimal::getStationId, dto.getStationId())
        ).stream().map(adoptAnimal -> {
            AnimalListItemVO animalListItemVO = new AnimalListItemVO();
            BeanUtil.copyProperties(adoptAnimal, animalListItemVO);
            return animalListItemVO;
        }).toList();

        if (vos.isEmpty()) return List.of();
        return vos;
    }

    @Override
    public void editRegisteredAnimal(AdoptionAnimalDetailVO info) {
        if (info == null || info.getId() == null) {
            throw new IllegalArgumentException("动物ID不能为空");
        }

        AdoptAnimal existing = getById(info.getId());
        if (existing == null) {
            throw new IllegalArgumentException("动物不存在：id=" + info.getId());
        }

        LambdaUpdateWrapper<AdoptAnimal> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AdoptAnimal::getId, info.getId());
        wrapper.set(info.getStationId() != null, AdoptAnimal::getStationId, info.getStationId());
        wrapper.set(StringUtils.hasText(info.getName()), AdoptAnimal::getName, info.getName());
        wrapper.set(StringUtils.hasText(info.getCover()), AdoptAnimal::getCover, info.getCover());
        wrapper.set(StringUtils.hasText(info.getGender()), AdoptAnimal::getGender, info.getGender());
        wrapper.set(StringUtils.hasText(info.getAnimalType()), AdoptAnimal::getAnimalType, info.getAnimalType());
        wrapper.set(StringUtils.hasText(info.getBreed()), AdoptAnimal::getBreed, info.getBreed());
        wrapper.set(info.getAge() != null, AdoptAnimal::getAge, info.getAge());
        wrapper.set(info.getAgeMonth() != null, AdoptAnimal::getAgeMonth, info.getAgeMonth());
        wrapper.set(info.getWeight() != null, AdoptAnimal::getWeight, info.getWeight());
        wrapper.set(StringUtils.hasText(info.getColor()), AdoptAnimal::getColor, info.getColor());
        wrapper.set(info.getIsSterilized() != null, AdoptAnimal::getIsSterilized, info.getIsSterilized());
        wrapper.set(info.getIsVaccinated() != null, AdoptAnimal::getIsVaccinated, info.getIsVaccinated());
        wrapper.set(info.getIsDewormed() != null, AdoptAnimal::getIsDewormed, info.getIsDewormed());
        wrapper.set(StringUtils.hasText(info.getHealthStatus()), AdoptAnimal::getHealthStatus, info.getHealthStatus());
        wrapper.set(StringUtils.hasText(info.getDisability()), AdoptAnimal::getDisability, info.getDisability());
        wrapper.set(StringUtils.hasText(info.getCharacterDesc()), AdoptAnimal::getCharacterDesc, info.getCharacterDesc());
        wrapper.set(StringUtils.hasText(info.getRescueStory()), AdoptAnimal::getRescueStory, info.getRescueStory());
        wrapper.set(StringUtils.hasText(info.getAdoptRequire()), AdoptAnimal::getAdoptRequire, info.getAdoptRequire());
        wrapper.set(StringUtils.hasText(info.getProvince()), AdoptAnimal::getProvince, info.getProvince());
        wrapper.set(StringUtils.hasText(info.getCity()), AdoptAnimal::getCity, info.getCity());
        wrapper.set(StringUtils.hasText(info.getDistrict()), AdoptAnimal::getDistrict, info.getDistrict());

        update(wrapper);
    }

    private String randomHexColor() {
        return String.format("#%06X", (int) (Math.random() * 0xFFFFFF));
    }


}
