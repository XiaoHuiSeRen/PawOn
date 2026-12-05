package com.pawon.volunteer.service;

import com.pawon.common.domain.Result;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.volunteer.domain.VolunteerApplication;
import com.pawon.volunteer.domain.VolunteerUserRel;
import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.volunteer.domain.dto.VolunteerFilterDto;
import com.pawon.volunteer.domain.vo.VolunteerApplicationCardVo;
import com.pawon.volunteer.domain.vo.VolunteerManagerCardVo;
import com.pawon.volunteer.domain.vo.VolunteerVo;

import java.util.List;

/**
 * <p>
 * 志愿者与用户关联表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-19
 */
public interface IVolunteerUserRelService extends IService<VolunteerUserRel> {

   List<VolunteerVo> getVolunteerList(VolunteerFilterDto dto);

    VolunteerManagerCardVo getVolunteerManagementData();

    VolunteerVo getVolunteerDetail(Long id);

    void updateVolunteerStatus(ReviewResultDto dto);
}
