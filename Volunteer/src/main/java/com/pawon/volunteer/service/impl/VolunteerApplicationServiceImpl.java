package com.pawon.volunteer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.authorization.domain.SysUserRole;
import com.pawon.authorization.service.ISysUserRoleService;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.volunteer.domain.VolunteerApplication;
import com.pawon.volunteer.domain.VolunteerStat;
import com.pawon.volunteer.domain.VolunteerUserRel;
import com.pawon.volunteer.domain.dto.VolunteerApplicationDto;
import com.pawon.volunteer.domain.dto.VolunteerApplicationListDto;
import com.pawon.volunteer.domain.vo.VolunteerApplicationCardVo;
import com.pawon.volunteer.mapper.VolunteerApplicationMapper;
import com.pawon.volunteer.service.IVolunteerApplicationService;

import com.pawon.volunteer.service.IVolunteerStatService;
import com.pawon.volunteer.service.IVolunteerUserRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 志愿者申请表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-19
 */
@Service
public class VolunteerApplicationServiceImpl extends ServiceImpl<VolunteerApplicationMapper, VolunteerApplication> implements IVolunteerApplicationService {

    @Autowired
    private IVolunteerUserRelService volunteerUserRelService;

    @Autowired
    private ISysUserRoleService sysUserRoleService;

    @Autowired
    private IVolunteerStatService volunteerStatService;

    @Override
    public void apply(VolunteerApplicationDto dto) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        VolunteerApplication application = new VolunteerApplication();
        BeanUtil.copyProperties(dto, application, "userId", "roles", "availableTime");
        application.setUserId(Long.parseLong(id));
        application.setRoles(String.join(",", dto.getRoles()));
        application.setAvailableTime(String.join(",", dto.getAvailableTime()));
        save(application);
    }

    @Override
    public List<VolunteerApplication> getApplyInfo(VolunteerApplicationListDto dto) {
        Page<VolunteerApplication> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        List<VolunteerApplication> list = list(page, new LambdaQueryWrapper<VolunteerApplication>()
                .like(StrUtil.isNotBlank(dto.getName()), VolunteerApplication::getName, dto.getName())
                .eq(StrUtil.isNotBlank(dto.getPhone()), VolunteerApplication::getPhone, dto.getPhone())
                .eq(StrUtil.isNotBlank(dto.getStatus()), VolunteerApplication::getStatus, dto.getStatus())
                .ge(dto.getStartTime() != null, VolunteerApplication::getCreatedAt, dto.getStartTime())
                .le(dto.getEndTime() != null, VolunteerApplication::getCreatedAt, dto.getEndTime())
        );

        if (list.isEmpty()) return List.of();

        return list;

    }

    @Override
    public void approve(ReviewResultDto dto) {
        update(new LambdaUpdateWrapper<VolunteerApplication>()
                .eq(VolunteerApplication::getId, dto.getId())
                .set(VolunteerApplication::getStatus, dto.getStatus())
                .set(StrUtil.isNotBlank(dto.getRemark()), VolunteerApplication::getReviewRemark, dto.getRemark().trim())
        );

        if (dto.getStatus().equals("passed")) {
            // 通过审核，更新用户信息
            VolunteerApplication volunteerApplication = getById(dto.getId());

            VolunteerUserRel rel = new VolunteerUserRel();
            rel.setUserId(volunteerApplication.getUserId());
            rel.setVolunteerId(volunteerApplication.getId());

            volunteerUserRelService.save(rel);

            // 添加用户角色
            SysUserRole role = new SysUserRole();
            role.setUserId(volunteerApplication.getUserId());
            role.setRoleId(5L);

            sysUserRoleService.save(role);

            // 添加志愿者数据统计
            VolunteerStat stat = new VolunteerStat();
            stat.setVolunteerId(volunteerApplication.getId());

            volunteerStatService.save(stat);
        }
    }

    @Override
    public VolunteerApplicationCardVo getApplyCardInfo() {
        // 获取总申请数
        long totalApplicationsCount = count();
        // 获取待审核申请数
        long pendingApplicationsCount = count(new LambdaQueryWrapper<VolunteerApplication>()
                .eq(VolunteerApplication::getStatus, "pending"));
        // 获取通过申请数
        long passedApplicationsCount = count(new LambdaQueryWrapper<VolunteerApplication>()
                .eq(VolunteerApplication::getStatus, "passed"));

        // 获取拒绝申请数
        long rejectedApplicationsCount = count(new LambdaQueryWrapper<VolunteerApplication>()
                .eq(VolunteerApplication::getStatus, "rejected"));

        return new VolunteerApplicationCardVo(totalApplicationsCount, pendingApplicationsCount, passedApplicationsCount, rejectedApplicationsCount);

    }
}
