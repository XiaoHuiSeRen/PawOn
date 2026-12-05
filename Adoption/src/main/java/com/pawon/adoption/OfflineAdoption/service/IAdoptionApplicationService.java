package com.pawon.adoption.OfflineAdoption.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.adoption.OfflineAdoption.domain.AdoptionApplication;
import com.pawon.adoption.OfflineAdoption.domain.dto.AdoptionApplicationFormDto;
import com.pawon.adoption.OfflineAdoption.domain.dto.AdoptionApplicationQueryDto;
import com.pawon.adoption.OfflineAdoption.domain.vo.AdoptionApplicationCardVo;
import com.pawon.adoption.OfflineAdoption.domain.vo.AdoptionApplicationsVo;
import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.ReviewResultDto;

import java.util.List;


/**
 * <p>
 * 领养申请表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-17
 */
public interface IAdoptionApplicationService extends IService<AdoptionApplication> {

    void submitAdoptionApplication(AdoptionApplicationFormDto form);

    List<AdoptionApplication> getAdoptionApplications(PageQuery page);

    List<AdoptionApplicationsVo> getAdoptionApplicationList(Long id);

    AdoptionApplicationCardVo getAdoptionApplicationCard(Long id);

    List<AdoptionApplicationsVo.AdoptionApplicationsForManagerVo> getAdoptionApplicationListByQueryDto(AdoptionApplicationQueryDto queryDto);

    AdoptionApplicationsVo.AdoptionApplicationsForManagerVo getAdoptionApplicationDetail(Long id);

    void approveAdoptionApplication(ReviewResultDto dto);
}
