package com.pawon.adoption.OfflineAdoption.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.adoption.OfflineAdoption.domain.AdoptAnimal;
import com.pawon.adoption.OfflineAdoption.domain.AdoptionApplication;
import com.pawon.adoption.OfflineAdoption.domain.AdoptionApplicationUser;
import com.pawon.adoption.OfflineAdoption.domain.RescueStation;
import com.pawon.adoption.OfflineAdoption.domain.dto.AdoptionApplicationFormDto;
import com.pawon.adoption.OfflineAdoption.domain.dto.AdoptionApplicationQueryDto;
import com.pawon.adoption.OfflineAdoption.domain.vo.AdoptionApplicationCardVo;
import com.pawon.adoption.OfflineAdoption.domain.vo.AdoptionApplicationsVo;
import com.pawon.adoption.OfflineAdoption.mapper.AdoptAnimalMapper;
import com.pawon.adoption.OfflineAdoption.mapper.AdoptionApplicationMapper;
import com.pawon.adoption.OfflineAdoption.service.IAdoptAnimalService;
import com.pawon.adoption.OfflineAdoption.service.IAdoptionApplicationService;
import com.pawon.adoption.OfflineAdoption.service.IAdoptionApplicationUserService;
import com.pawon.adoption.OfflineAdoption.service.IRescueStationService;
import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.rescuestation.domain.RescueApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 领养申请表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-17
 */
@Service
public class AdoptionApplicationServiceImpl extends ServiceImpl<AdoptionApplicationMapper, AdoptionApplication> implements IAdoptionApplicationService {

    @Autowired
    private IAdoptionApplicationUserService adoptionApplicationUserService;

    @Autowired
    private IRescueStationService rescueStationService;

    @Autowired
    @Lazy
    private IAdoptAnimalService adoptAnimalService;

    @Override
    public void submitAdoptionApplication(AdoptionApplicationFormDto form) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        AdoptionApplication adoptionApplication = new AdoptionApplication();
        BeanUtil.copyProperties(form, adoptionApplication);
        save(adoptionApplication);

        AdoptionApplicationUser adoptionApplicationUser = new AdoptionApplicationUser();
        adoptionApplicationUser.setApplicationId(adoptionApplication.getId());
        adoptionApplicationUser.setUserId(Long.parseLong(id));
        adoptionApplicationUserService.save(adoptionApplicationUser);

        // 变更动物状态
        adoptAnimalService.update(new LambdaUpdateWrapper<AdoptAnimal>()
                .set(AdoptAnimal::getStatus, "reviewing")
                .eq(AdoptAnimal::getId, form.getAnimalId())
        );
    }

    @Override
    public List<AdoptionApplication> getAdoptionApplications(PageQuery page) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        Page<AdoptionApplication> adoptionApplicationPage = new Page<>(page.getPageNum(), page.getPageSize());

        List<Long> ids = adoptionApplicationUserService.list(new LambdaQueryWrapper<AdoptionApplicationUser>()
                .select(AdoptionApplicationUser::getApplicationId)
                .eq(AdoptionApplicationUser::getUserId, Long.parseLong(id))
        ).stream().map(AdoptionApplicationUser::getApplicationId).toList();

        if (ids.isEmpty()) return List.of();

        List<AdoptionApplication> adoptionApplications = list(adoptionApplicationPage, new LambdaQueryWrapper<AdoptionApplication>()
                .in(AdoptionApplication::getId, ids));

        if (adoptionApplications.isEmpty()) return List.of();

        return adoptionApplications;
    }

    @Override
    public List<AdoptionApplicationsVo> getAdoptionApplicationList(Long id) {
        List<AdoptionApplication> adoptionApplications = list(new LambdaQueryWrapper<AdoptionApplication>()
                .select(AdoptionApplication::getId, AdoptionApplication::getApplicantName, AdoptionApplication::getAnimalId, AdoptionApplication::getCreatedAt, AdoptionApplication::getStatus)
                .eq(id != null, AdoptionApplication::getStationId, id)
        );

        // 获取动物信息
        List<Long> ids = adoptionApplications.stream().map(AdoptionApplication::getAnimalId).toList();

        if (ids.isEmpty()) return List.of();

        Map<Long, List<String>> map = new HashMap<>();
        adoptAnimalService.listByIds(ids).forEach(adoptAnimal -> {
            String name = adoptAnimal.getName();
            String animalType = adoptAnimal.getAnimalType();
            map.put(adoptAnimal.getId(), List.of(name, animalType));
        });

        List<AdoptionApplicationsVo> adoptionApplicationsVoList = new ArrayList<>();
        adoptionApplications.forEach(adoptionApplication -> {
            AdoptionApplicationsVo adoptionApplicationsVo = new AdoptionApplicationsVo();
            adoptionApplicationsVo.setId(adoptionApplication.getId());
            adoptionApplicationsVo.setApplicant(adoptionApplication.getApplicantName());
            adoptionApplicationsVo.setAnimalName(map.get(adoptionApplication.getAnimalId()).get(0));
            adoptionApplicationsVo.setAnimalType(map.get(adoptionApplication.getAnimalId()).get(1));
            adoptionApplicationsVo.setApplicationDate(adoptionApplication.getCreatedAt());
            adoptionApplicationsVo.setStatus(adoptionApplication.getStatus());
            adoptionApplicationsVoList.add(adoptionApplicationsVo);
        });

        if (adoptionApplications.isEmpty()) return List.of();

        return adoptionApplicationsVoList;
    }

    @Override
    public AdoptionApplicationCardVo getAdoptionApplicationCard(Long id) {
        // 总申请数
        long totalAdoptionApplicationCount = count(new LambdaQueryWrapper<AdoptionApplication>()
                .eq(id != null, AdoptionApplication::getStationId, id)
        );

        // 待审核申请数
        long pendingAdoptionApplicationCount = count(new LambdaQueryWrapper<AdoptionApplication>()
                .eq(id != null, AdoptionApplication::getStatus, "pending"));

        // 已通过申请数
        long adoptedAdoptionApplicationCount = count(new LambdaQueryWrapper<AdoptionApplication>()
                .eq(id != null, AdoptionApplication::getStatus, "adopted"));

        // 已拒绝申请数
        long rejectedAdoptionApplicationCount = count(new LambdaQueryWrapper<AdoptionApplication>()
                .eq(id != null, AdoptionApplication::getStatus, "rejected"));

        AdoptionApplicationCardVo adoptionApplicationCardVo = new AdoptionApplicationCardVo();
        adoptionApplicationCardVo.setTotalAdoptionApplicationCount(totalAdoptionApplicationCount);
        adoptionApplicationCardVo.setPendingAdoptionApplicationCount(pendingAdoptionApplicationCount);
        adoptionApplicationCardVo.setAdoptedAdoptionApplicationCount(adoptedAdoptionApplicationCount);
        adoptionApplicationCardVo.setRejectedAdoptionApplicationCount(rejectedAdoptionApplicationCount);

        return adoptionApplicationCardVo;
    }

    @Override
    public List<AdoptionApplicationsVo.AdoptionApplicationsForManagerVo> getAdoptionApplicationListByQueryDto(AdoptionApplicationQueryDto queryDto) {
        Page<AdoptionApplication> page = new Page<>(queryDto.getPageNum(), queryDto.getPageSize());

        List<AdoptionApplication> adoptionApplications = list(page, new LambdaQueryWrapper<AdoptionApplication>()
                .eq(queryDto.getStationId() != null, AdoptionApplication::getStationId, queryDto.getStationId())
                .like(StrUtil.isNotBlank(queryDto.getApplicant()), AdoptionApplication::getApplicantName, queryDto.getApplicant())
                .eq(StrUtil.isNotBlank(queryDto.getPhone()), AdoptionApplication::getPhone, queryDto.getPhone())
                .eq(StrUtil.isNotBlank(queryDto.getStatus()), AdoptionApplication::getStatus, queryDto.getStatus())
                .ge(queryDto.getStartTime() != null, AdoptionApplication::getCreatedAt, queryDto.getStartTime())
                .le(queryDto.getEndTime() != null, AdoptionApplication::getCreatedAt, queryDto.getEndTime())
                .orderByDesc(AdoptionApplication::getCreatedAt)
        );

        // 填充动物信息
        Set<Long> animalIds = adoptionApplications.stream()
                .map(AdoptionApplication::getAnimalId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, AdoptAnimal> animalMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(animalIds)) {
            List<AdoptAnimal> animals = adoptAnimalService.listByIds(animalIds);
            animalMap = animals.stream()
                    .collect(Collectors.toMap(AdoptAnimal::getId, a -> a, (a, b) -> a));
        }

        // 填充救助站信息
        Set<Long> stationIds = animalMap.values().stream()
                .map(AdoptAnimal::getStationId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, RescueStation> stationMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(stationIds)) {
            List<RescueStation> stations = rescueStationService.listByIds(stationIds);
            stationMap = stations.stream()
                    .collect(Collectors.toMap(RescueStation::getId, s -> s, (a, b) -> a));
        }

        final Map<Long, AdoptAnimal> finalAnimalMap = animalMap;
        final Map<Long, RescueStation> finalStationMap = stationMap;

        return adoptionApplications.stream()
                .map(application -> {
                    AdoptionApplicationsVo.AdoptionApplicationsForManagerVo vo = new AdoptionApplicationsVo.AdoptionApplicationsForManagerVo();

                    // 基础字段
                    vo.setId(application.getId());
                    vo.setApplicant(application.getApplicantName());
                    vo.setApplicationDate(application.getCreatedAt());
                    vo.setStatus(application.getStatus());
                    vo.setAnimalId(application.getAnimalId());
                    vo.setApplicantPhone(application.getPhone());

                    // 动物信息
                    AdoptAnimal animal = finalAnimalMap.get(application.getAnimalId());
                    if (animal != null) {
                        vo.setAnimalName(animal.getName());
                        vo.setAnimalType(animal.getAnimalType());

                        // 救助站信息
                        Long stationId = animal.getStationId();
                        vo.setStationId(stationId);
                        if (stationId != null) {
                            RescueStation station = finalStationMap.get(stationId);
                            if (station != null) {
                                vo.setStationName(station.getName());
                            }
                        }
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public AdoptionApplicationsVo.AdoptionApplicationsForManagerVo getAdoptionApplicationDetail(Long id) {
        AdoptionApplication adoptionApplication = getById(id);
        AdoptionApplicationsVo.AdoptionApplicationsForManagerVo vo = new AdoptionApplicationsVo.AdoptionApplicationsForManagerVo();
        if (adoptionApplication != null) {

            // 填充基础字段
            vo.setApplicant(adoptionApplication.getApplicantName());
            vo.setApplicantPhone(adoptionApplication.getPhone());
            vo.setApplicationDate(adoptionApplication.getCreatedAt());
            vo.setId(adoptionApplication.getId());
            vo.setStatus(adoptionApplication.getStatus());

            // 填充动物信息
            AdoptAnimal adoptAnimal = adoptAnimalService.getById(adoptionApplication.getAnimalId());
            if (adoptAnimal != null) {
                vo.setAnimalId(adoptAnimal.getId());
                vo.setAnimalName(adoptAnimal.getName());
                vo.setAnimalType(adoptAnimal.getAnimalType());

                // 填充救助站信息
                RescueStation rescueStation = rescueStationService.getById(adoptAnimal.getStationId());
                if (rescueStation != null) {
                    vo.setStationId(rescueStation.getId());
                    vo.setStationName(rescueStation.getName());
                }
            }
        }
        return vo;
    }

    @Override
    public void approveAdoptionApplication(ReviewResultDto dto) {
        Long id = dto.getId();
        String status = dto.getStatus();
        String remark = dto.getRemark();

        update(new LambdaUpdateWrapper<AdoptionApplication>()
                .eq(id != null, AdoptionApplication::getId, id)
                .set(StrUtil.isNotBlank(status), AdoptionApplication::getStatus, status)
                .set(StrUtil.isNotBlank(remark), AdoptionApplication::getReviewRemark, remark.trim())
        );
    }
}
