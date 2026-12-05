package com.pawon.aid.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.aid.domain.AnimalReport;
import com.pawon.aid.domain.dto.AnimalReportForm;
import com.pawon.aid.domain.dto.AssignDto;
import com.pawon.aid.domain.dto.ReportListQueryDto;
import com.pawon.aid.domain.vo.AidReportCardVo;
import com.pawon.aid.domain.vo.ReportRecordDetailVo;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.domain.PageQuery;
import io.minio.errors.MinioException;

import java.io.IOException;
import java.util.List;


/**
 * <p>
 * 流浪动物求助报告表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-12
 */
public interface IAnimalReportService extends IService<AnimalReport> {

    void submitReport(AnimalReportForm form) throws IOException, MinioException;

    List<AnimalReport> getMyReports(PageQuery page);

    AidReportCardVo getStatistics();

    List<AnimalReport> getList(ReportListQueryDto dto);

    ReportRecordDetailVo getDetail(Long id) throws QueryOperationException;

    void assignReport(AssignDto assignDto);
}
