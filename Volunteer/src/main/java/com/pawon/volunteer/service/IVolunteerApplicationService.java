package com.pawon.volunteer.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.volunteer.domain.VolunteerApplication;
import com.pawon.volunteer.domain.dto.VolunteerApplicationDto;
import com.pawon.volunteer.domain.dto.VolunteerApplicationListDto;
import com.pawon.volunteer.domain.vo.VolunteerApplicationCardVo;

import java.util.List;


/**
 * <p>
 * 志愿者申请表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-19
 */
public interface IVolunteerApplicationService extends IService<VolunteerApplication> {

    void apply(VolunteerApplicationDto dto);

    List<VolunteerApplication> getApplyInfo(VolunteerApplicationListDto dto);

    void approve(ReviewResultDto dto);

    VolunteerApplicationCardVo getApplyCardInfo();
}
