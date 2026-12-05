package com.pawon.rescuestation.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.rescuestation.domain.RescueApplication;
import com.pawon.rescuestation.domain.dto.RescueApplicationDto;
import com.pawon.rescuestation.domain.dto.StationQueryDto;
import com.pawon.rescuestation.domain.vo.RescueApplicationVo;
import com.pawon.rescuestation.domain.vo.StationCardDataVo;
import io.minio.errors.MinioException;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 救助站申请表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
public interface IRescueApplicationService extends IService<RescueApplication> {

    void create(RescueApplicationDto dto) throws IOException, MinioException;

    void join(RescueApplicationDto dto) throws MinioException, IOException;

    List<RescueApplication> getShelterApplicationList(PageQuery page);

    List<RescueApplicationVo> getShelterApplicationListForChart(StationQueryDto dto);

    RescueApplication getShelterApplicationDetail(Integer id);

    StationCardDataVo.StationApplicationManageCardDataVo getShelterApplicationCardData();

    void approveRescueApplication(ReviewResultDto dto);
}
