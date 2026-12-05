package com.pawon.rescuestation.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.authorization.domain.SysUser;
import com.pawon.authorization.service.ISysUserService;
import com.pawon.common.Exception.UpdateOperationException;
import com.pawon.rescuestation.domain.RescueStation;
import com.pawon.rescuestation.domain.dto.StationQueryDto;
import com.pawon.rescuestation.domain.vo.*;
import com.pawon.rescuestation.mapper.RescueStationMapper;
import com.pawon.rescuestation.service.IRescueStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.lang.Long.sum;

/**
 * <p>
 * 已合作救助站表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@Service
public class RescueStationServiceImpl extends ServiceImpl<RescueStationMapper, RescueStation> implements IRescueStationService {

    @Autowired
    private ISysUserService sysUserService;

    @Override
    public List<RescueStationVo> getAllRescueStations() {
        List<RescueStationVo> stationVos = list().stream().map(rescueStation -> {
            RescueStationVo rescueStationVo = new RescueStationVo();
            rescueStationVo.setId(rescueStation.getId());
            rescueStationVo.setName(rescueStation.getName());
            return rescueStationVo;
        }).toList();

        if (stationVos.isEmpty()) return List.of();
        return stationVos;
    }

    @Override
    public List<StationAnimalCountVo> getStationAnimalCount() {
        List<StationAnimalCountVo> animalCountVos = list(new LambdaQueryWrapper<RescueStation>()
                .select(RescueStation::getName, RescueStation::getAnimalCount)
        ).stream().map(rescueStation -> {
            StationAnimalCountVo stationAnimalCountVo = new StationAnimalCountVo();
            stationAnimalCountVo.setStationName(rescueStation.getName());
            stationAnimalCountVo.setAnimalCount(rescueStation.getAnimalCount());
            return stationAnimalCountVo;
        }).toList();

        if (animalCountVos.isEmpty()) return List.of();
        return animalCountVos;
    }

    @Override
    public StationCardDataVo getStationCardData() {
        // 获取救助站数量
        long stationCount = count();

        // 获取仍在正常运营的救助站数量
        long activeStationCount = count(new LambdaQueryWrapper<RescueStation>()
                .eq(RescueStation::getStatus, "active")
        );

        // 获取已停用的救助站数量
        long disabledStationCount = count(new LambdaQueryWrapper<RescueStation>()
                .eq(RescueStation::getStatus, "disabled")
        );

        // 获取所有救助站的动物总数
        long totalAnimalCount = list(new LambdaQueryWrapper<RescueStation>().select(RescueStation::getAnimalCount)).stream().mapToLong(RescueStation::getAnimalCount).sum();

        return new StationCardDataVo(stationCount, activeStationCount, disabledStationCount, totalAnimalCount);
    }

    @Override
    public List<RescueStationListVo> getStationData(StationQueryDto dto) {
        Page<RescueStation> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<RescueStation> list = list(page, new LambdaQueryWrapper<RescueStation>()
                .like(StrUtil.isNotBlank(dto.getName()), RescueStation::getName, dto.getName())
                .like(StrUtil.isNotBlank(dto.getCity()), RescueStation::getCity, dto.getCity())
                .eq(StrUtil.isNotBlank(dto.getStatus()), RescueStation::getStatus, dto.getStatus())
                .eq(StrUtil.isNotBlank(dto.getType()), RescueStation::getType, dto.getType())
        );

        if (list.isEmpty()) return List.of();

        return list.stream().map(rescueStation -> {
            RescueStationListVo rescueStationListVo = new RescueStationListVo();
            BeanUtil.copyProperties(rescueStation, rescueStationListVo);
            return rescueStationListVo;
        }).toList();
    }

    @Override
    public StationDetailVo getStationDetail(Long id) {
        StationDetailVo vo = new StationDetailVo();
        RescueStation station = getById(id);
        BeanUtil.copyProperties(station, vo);

        // 填充负责人信息
        Long personResponsibleId = station.getUserId();
        SysUser personResponsible = sysUserService.getById(personResponsibleId);
        vo.setStationPersonResponsible(personResponsible.getNickname());
        vo.setStationPersonEmail(personResponsible.getEmail());
        vo.setStationPersonPhone(personResponsible.getPhone());

        return vo;
    }

    @Override
    public void updateStation(StationDetailVo station) throws UpdateOperationException {

        boolean update = update(new LambdaUpdateWrapper<RescueStation>()
                .eq(RescueStation::getId, station.getId())
                .set(station.getUserId() != null, RescueStation::getUserId, station.getUserId())
                .set(station.getName() != null, RescueStation::getName, station.getName())
                .set(station.getCity() != null, RescueStation::getCity, station.getCity())
                .set(station.getContactName() != null, RescueStation::getContactName, station.getContactName())
                .set(station.getPhone() != null, RescueStation::getPhone, station.getPhone())
                .set(station.getWechat() != null, RescueStation::getWechat, station.getWechat())
                .set(station.getIntro() != null, RescueStation::getIntro, station.getIntro())
                .set(station.getLogo() != null, RescueStation::getLogo, station.getLogo())
                .set(station.getStatus() != null, RescueStation::getStatus, station.getStatus())
                .set(station.getType() != null, RescueStation::getType, station.getType())
        );

        if (!update) throw new UpdateOperationException("更新失败");
    }

    @Override
    public RescueStationVo getTarget() {
        // 根据用户id 查询其负责的救助站名称
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        RescueStation station = getOne(new LambdaQueryWrapper<RescueStation>()
                .eq(RescueStation::getUserId, id)
        );

        RescueStationVo rescueStationVo = new RescueStationVo();
        rescueStationVo.setId(station.getId());
        rescueStationVo.setName(station.getName());
        return rescueStationVo;
    }
}
