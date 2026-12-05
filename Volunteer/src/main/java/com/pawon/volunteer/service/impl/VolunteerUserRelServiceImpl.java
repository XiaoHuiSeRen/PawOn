package com.pawon.volunteer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.volunteer.domain.VolunteerApplication;
import com.pawon.volunteer.domain.VolunteerStat;
import com.pawon.volunteer.domain.VolunteerUserRel;
import com.pawon.volunteer.domain.dto.VolunteerFilterDto;
import com.pawon.volunteer.domain.vo.VolunteerManagerCardVo;
import com.pawon.volunteer.domain.vo.VolunteerVo;
import com.pawon.volunteer.mapper.VolunteerUserRelMapper;
import com.pawon.volunteer.service.IVolunteerApplicationService;
import com.pawon.volunteer.service.IVolunteerStatService;
import com.pawon.volunteer.service.IVolunteerUserRelService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 志愿者与用户关联表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-19
 */
@Service
public class VolunteerUserRelServiceImpl extends ServiceImpl<VolunteerUserRelMapper, VolunteerUserRel> implements IVolunteerUserRelService {

    @Lazy
    @Autowired
    private IVolunteerApplicationService volunteerApplicationService;

    @Autowired
    private IVolunteerStatService volunteerStatService;

    @Override
    public List<VolunteerVo> getVolunteerList(VolunteerFilterDto dto) {
        // 如果传了 volunteerStatus 先查出符合条件的 volunteerId 列表
        Set<Long> matchedVolunteerIds = null;
        if (StrUtil.isNotBlank(dto.getVolunteerStatus())) {
            List<VolunteerUserRel> rels = list(new LambdaQueryWrapper<VolunteerUserRel>()
                    .eq(VolunteerUserRel::getStatus, dto.getVolunteerStatus())
            );
            matchedVolunteerIds = rels.stream()
                    .map(VolunteerUserRel::getVolunteerId)
                    .collect(Collectors.toSet());

            // 没有任何关联记录 直接返回空
            if (matchedVolunteerIds.isEmpty()) {
                return List.of();
            }
        }

        // 查询 VolunteerApplication
        Page<VolunteerApplication> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<VolunteerApplication> wrapper = new LambdaQueryWrapper<VolunteerApplication>()
                .like(StrUtil.isNotBlank(dto.getName()), VolunteerApplication::getName, dto.getName())
                .eq(StrUtil.isNotBlank(dto.getPhone()), VolunteerApplication::getPhone, dto.getPhone())
                .ge(dto.getStartTime() != null, VolunteerApplication::getCreatedAt, dto.getStartTime())
                .le(dto.getEndTime() != null, VolunteerApplication::getCreatedAt, dto.getEndTime());

        // 用 matchedVolunteerIds 限制 VolunteerApplication 的分页范围
        if (matchedVolunteerIds != null) {
            wrapper.in(VolunteerApplication::getId, matchedVolunteerIds);
        }

        List<VolunteerApplication> volunteerApplications = volunteerApplicationService.list(page, wrapper);

        if (volunteerApplications.isEmpty()) {
            return List.of();
        }

        // 批量查状态
        List<Long> applicationIds = volunteerApplications.stream()
                .map(VolunteerApplication::getId)
                .collect(Collectors.toList());

        Map<Long, String> statusMap = list(new LambdaQueryWrapper<VolunteerUserRel>()
                .in(VolunteerUserRel::getVolunteerId, applicationIds)
        ).stream().collect(Collectors.toMap(
                VolunteerUserRel::getVolunteerId,
                VolunteerUserRel::getStatus,
                (existing, replacement) -> existing
        ));

        // 转 VO
        List<VolunteerVo> vos = new ArrayList<>(volunteerApplications.size());
        for (VolunteerApplication app : volunteerApplications) {
            VolunteerVo vo = new VolunteerVo();
            BeanUtil.copyProperties(app, vo);
            vo.setVolunteerStatus(statusMap.getOrDefault(app.getId(), "unknown"));
            vos.add(vo);
        }

        // role 过滤
        if (dto.getRole() != null && !dto.getRole().isEmpty()) {
            vos = vos.stream().filter(vo -> {
                        String roles = vo.getRoles();
                        if (StrUtil.isBlank(roles)) return false;
                        // 按逗号拆开，看是否存在匹配
                        Set<String> roleSet = Arrays.stream(roles.split("[,，]"))
                                .map(String::trim)
                                .collect(Collectors.toSet());
                        return dto.getRole().stream().anyMatch(roleSet::contains);
                    })
                    .collect(Collectors.toList());
        }

        return vos;
    }

    @Override
    public VolunteerManagerCardVo getVolunteerManagementData() {
        // 获取志愿者总数
        long totalVolunteers = count();

        // 获取正常在职的志愿者数
        long pendingVolunteers = count(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getStatus, "active"));

        // 获取离职或已停用的志愿者数
        long inactiveVolunteers = count(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getStatus, "disabled"));

        // 总服务时长
       int totalServiceHours = volunteerStatService.list(new LambdaQueryWrapper<VolunteerStat>()
                .select(VolunteerStat::getServiceHours)
        ).stream().mapToInt(VolunteerStat::getServiceHours).sum();

        return new VolunteerManagerCardVo(totalVolunteers, pendingVolunteers, inactiveVolunteers, totalServiceHours);
    }

    @Override
    public VolunteerVo getVolunteerDetail(Long id) {
        VolunteerApplication volunteerApplication = volunteerApplicationService.getById(id);
        VolunteerVo vo = new VolunteerVo();
        BeanUtil.copyProperties(volunteerApplication, vo);

        VolunteerUserRel volunteerUserRel = getOne(new LambdaQueryWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getVolunteerId, id)
        );

        vo.setVolunteerStatus(volunteerUserRel.getStatus());

        return vo;
    }

    @Override
    public void updateVolunteerStatus(ReviewResultDto dto) {
        update(new LambdaUpdateWrapper<VolunteerUserRel>()
                .eq(VolunteerUserRel::getVolunteerId, dto.getId())
                .set(VolunteerUserRel::getStatus, dto.getStatus())
        );
    }
}
