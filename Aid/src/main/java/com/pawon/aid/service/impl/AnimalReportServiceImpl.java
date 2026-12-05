package com.pawon.aid.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.aid.domain.AnimalReport;
import com.pawon.aid.domain.AnimalReportPhoto;
import com.pawon.aid.domain.AnimalReportUser;
import com.pawon.aid.domain.dto.AnimalReportForm;
import com.pawon.aid.domain.dto.AssignDto;
import com.pawon.aid.domain.dto.ReportListQueryDto;
import com.pawon.aid.domain.vo.AidReportCardVo;
import com.pawon.aid.domain.vo.ReportRecordDetailVo;
import com.pawon.aid.mapper.AnimalReportMapper;
import com.pawon.aid.service.IAnimalReportPhotoService;
import com.pawon.aid.service.IAnimalReportService;

import com.pawon.aid.service.IAnimalReportUserService;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.domain.PageQuery;
import com.pawon.rescuestation.domain.RescueStation;
import com.pawon.rescuestation.service.IRescueStationService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * <p>
 * 流浪动物求助报告表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-12
 */
@Service
public class AnimalReportServiceImpl extends ServiceImpl<AnimalReportMapper, AnimalReport> implements IAnimalReportService {

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Autowired
    private MinioClient client;

    @Autowired
    private IAnimalReportPhotoService animalReportPhotoService;

    @Autowired
    private IAnimalReportUserService animalReportUserService;

    @Autowired
    private IRescueStationService rescueStationService;

    @Override
    public void submitReport(AnimalReportForm form) throws IOException, MinioException {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        AnimalReport report = getAnimalReport(form);

        boolean save = save(report);
        if (!save) {
            throw new RuntimeException("提交求助报告失败");
        }

        // 填充关联关系
        animalReportUserService.save(
                new AnimalReportUser(report.getId(), Long.parseLong(id))
        );

        // 图片访问地址
        MultipartFile[] photos = form.getPhotos();
        if (photos != null) {
            for (MultipartFile photo : photos) {
                AnimalReportPhoto animalReportPhoto = new AnimalReportPhoto();
                animalReportPhoto.setReportId(report.getId());
                String suffix = Objects.requireNonNull(photo.getOriginalFilename()).substring(photo.getOriginalFilename().lastIndexOf(".") + 1);
                String fileName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;

                String url = endpoint + "/" + bucketName + "/" + fileName;
                animalReportPhoto.setUrl(url);
                animalReportPhoto.setFileName(fileName);
                animalReportPhoto.setFileSize((int) photo.getSize());
                animalReportPhoto.setMimeType(photo.getContentType());
                animalReportPhoto.setSort(0);

                try (InputStream is = photo.getInputStream()) {
                    client.putObject(PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(is, photo.getSize(), -1L)
                            .contentType(photo.getContentType())
                            .build());
                }
                boolean photoSave = animalReportPhotoService.save(animalReportPhoto);
                if (!photoSave) {
                    throw new RuntimeException("提交求助报告图片失败");
                }
            }
        }
    }

    @Override
    public List<AnimalReport> getMyReports(PageQuery page) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        Page<AnimalReport> pageResult = new Page<>(page.getPageNum(), page.getPageSize());

        // 根据用户id获取关联关系
        List<AnimalReportUser> reportIds = animalReportUserService.list(new LambdaQueryWrapper<AnimalReportUser>()
                .eq(AnimalReportUser::getUserId, Long.parseLong(id))
                .select(AnimalReportUser::getReportId)
        );

        if (reportIds.isEmpty()) return List.of();

        // 获取求助报告
        List<AnimalReport> reports = list(pageResult, new LambdaQueryWrapper<AnimalReport>()
                .in(!reportIds.isEmpty(), AnimalReport::getId, reportIds.stream().map(AnimalReportUser::getReportId).toList())
                .orderByDesc(AnimalReport::getFoundTime)
        );

        if (reports.isEmpty()) return List.of();

        return reports;
    }

    @Override
    public AidReportCardVo getStatistics() {
        AidReportCardVo vo = new AidReportCardVo();

        // 总求助数量
        long totalAids = count();
        vo.setTotalAids(totalAids);
        // 待处理求助数量
        long pendingAids = count(new LambdaQueryWrapper<AnimalReport>()
                .eq(AnimalReport::getStatus, 0)
        );
        vo.setPendingAids(pendingAids);
        // 救助中求助数量
        long rescuingAids = count(new LambdaQueryWrapper<AnimalReport>()
                .eq(AnimalReport::getStatus, 2)
        );
        vo.setRescuingAids(rescuingAids);
        // 已完成求助数量
        long completedAids = count(new LambdaQueryWrapper<AnimalReport>()
                .eq(AnimalReport::getStatus, 3)
        );
        vo.setCompletedAids(completedAids);

        return vo;
    }

    @Override
    public List<AnimalReport> getList(ReportListQueryDto dto) {
        Page<AnimalReport> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return list(page, new LambdaQueryWrapper<AnimalReport>()
                .eq(dto.getStatus() != null, AnimalReport::getStatus, dto.getStatus())
                .orderByDesc(AnimalReport::getFoundTime)
        );
    }

    @Override
    public ReportRecordDetailVo getDetail(Long id) throws QueryOperationException {
        AnimalReport animalReport = getById(id);

        if (animalReport == null) throw new QueryOperationException("求助记录不存在");

        Long stationId = animalReport.getStationId();
        RescueStation rescueStation = rescueStationService.getById(stationId);

        ReportRecordDetailVo vo = new ReportRecordDetailVo();
        BeanUtil.copyProperties(animalReport, vo);

        if (rescueStation != null) {
            vo.setStationName(rescueStation.getName());
            vo.setStationContact(rescueStation.getPhone());
        }

        return vo;
    }

    @Override
    public void assignReport(AssignDto assignDto) {
        // 存在性校验
        AnimalReport animalReport = getById(assignDto.getId());
        if (animalReport == null) throw new RuntimeException("求助记录不存在");

        RescueStation rescueStation = rescueStationService.getById(assignDto.getStationId());
        if (rescueStation == null) throw new RuntimeException("救助站不存在");

        update(new LambdaUpdateWrapper<AnimalReport>()
                .eq(AnimalReport::getId, assignDto.getId())
                .set(AnimalReport::getStatus, 1)
                .set(AnimalReport::getStationId, assignDto.getStationId())
                .set(StrUtil.isNotBlank(assignDto.getReviewNotes()), AnimalReport::getReviewNotes, assignDto.getReviewNotes())
        );
    }

    private static AnimalReport getAnimalReport(AnimalReportForm form) {
        AnimalReport report = new AnimalReport();
        report.setLocation(form.getLocation());
        report.setFoundTime(form.getFoundTime());
        report.setStillThere(form.getStillThere());
        report.setAnimalType(form.getAnimalType());
        report.setInjured(form.getInjured());
        report.setConditionDesc(form.getCondition());
        report.setReporterName(form.getName());
        report.setPhone(form.getPhone());
        report.setWechat(form.getWechat());
        report.setCanHelp(form.getCanHelp());
        report.setRemark(form.getRemark());
        report.setAgree(form.getAgree());
        return report;
    }
}
