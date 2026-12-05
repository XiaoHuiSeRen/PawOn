package com.pawon.rescuestation.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.common.Exception.UpdateOperationException;
import com.pawon.rescuestation.domain.RescueStation;
import com.pawon.rescuestation.domain.dto.StationQueryDto;
import com.pawon.rescuestation.domain.vo.*;

import java.util.List;

/**
 * <p>
 * 已合作救助站表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
public interface IRescueStationService extends IService<RescueStation> {

    List<RescueStationVo> getAllRescueStations();

    List<StationAnimalCountVo> getStationAnimalCount();

    StationCardDataVo getStationCardData();

    List<RescueStationListVo> getStationData(StationQueryDto dto);

    StationDetailVo getStationDetail(Long id);

    void updateStation(StationDetailVo station) throws UpdateOperationException;

    RescueStationVo getTarget();
}
