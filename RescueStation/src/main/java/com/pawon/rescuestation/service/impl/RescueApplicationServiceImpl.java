package com.pawon.rescuestation.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.authorization.domain.SysUser;
import com.pawon.authorization.service.ISysUserService;
import com.pawon.common.domain.PageQuery;
import com.pawon.common.domain.ReviewResultDto;
import com.pawon.rescuestation.domain.RescueApplication;
import com.pawon.rescuestation.domain.RescueApplicationPhoto;
import com.pawon.rescuestation.domain.RescueApplicationUserRel;
import com.pawon.rescuestation.domain.dto.RescueApplicationDto;
import com.pawon.rescuestation.domain.dto.StationQueryDto;
import com.pawon.rescuestation.domain.vo.RescueApplicationVo;
import com.pawon.rescuestation.domain.vo.RescueStationVo;
import com.pawon.rescuestation.domain.vo.StationCardDataVo;
import com.pawon.rescuestation.mapper.RescueApplicationMapper;
import com.pawon.rescuestation.service.IRescueApplicationPhotoService;
import com.pawon.rescuestation.service.IRescueApplicationService;
import com.pawon.rescuestation.service.IRescueApplicationUserRelService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * <p>
 * 救助站申请表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-24
 */
@Service
public class RescueApplicationServiceImpl extends ServiceImpl<RescueApplicationMapper, RescueApplication> implements IRescueApplicationService {

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Autowired
    private MinioClient client;

    @Autowired
    private IRescueApplicationPhotoService rescueApplicationPhotoService;

    @Autowired
    private IRescueApplicationUserRelService rescueApplicationUserRelService;

    @Autowired
    private ISysUserService sysUserService;

    @Override
    public void create(RescueApplicationDto dto) throws IOException, MinioException {
        handlerApplications(dto);
    }

    @Override
    public void join(RescueApplicationDto dto) throws MinioException, IOException {
        handlerApplications(dto);
    }

    @Override
    public List<RescueApplication> getShelterApplicationList(PageQuery page) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        Page<RescueApplication> pageQuery = new Page<>(page.getPageNum(), page.getPageSize());

        // 获取用户关联的所有申请id
        List<Long> ids = rescueApplicationUserRelService.list(new LambdaQueryWrapper<RescueApplicationUserRel>()
                        .eq(RescueApplicationUserRel::getUserId, Long.parseLong(id))
                        .select(RescueApplicationUserRel::getApplicationId))
                .stream().map(RescueApplicationUserRel::getApplicationId).toList();

        if (ids.isEmpty()) return List.of();

        // 获取这些申请id对应的所有申请
        List<RescueApplication> applications = list(pageQuery, new LambdaQueryWrapper<RescueApplication>()
                .in(RescueApplication::getId, ids)
                .orderByDesc(RescueApplication::getCreatedAt)
        );

        if (applications.isEmpty()) return List.of();

        return applications;
    }

    private void handlerApplications(RescueApplicationDto dto) throws IOException, MinioException {
        RescueApplication application = getRescueApplication(dto);
        save(application);

        if (dto.getQualificationFiles() != null && dto.getQualificationFiles().length > 0) {
            MultipartFile[] files = dto.getQualificationFiles();
            for (MultipartFile file : files) {
                RescueApplicationPhoto photo = new RescueApplicationPhoto();
                photo.setApplicationId(application.getId());

                String suffix = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf(".") + 1);
                String fileName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;
                String url = endpoint + "/" + bucketName + "/" + fileName;
                photo.setUrl(url);
                photo.setFileName(fileName);
                photo.setMimeType(file.getContentType());

                // 保存图片到minio
                try (InputStream is = file.getInputStream()) {
                    client.putObject(PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(is, file.getSize(), -1L)
                            .contentType(file.getContentType())
                            .build());
                }

                boolean save = rescueApplicationPhotoService.save(photo);
                if (!save) {
                    throw new RuntimeException("保存图片失败");
                }
            }
        }

        // 填充用户与申请关联关系
        RescueApplicationUserRel rescueApplicationUserRel = new RescueApplicationUserRel();
        rescueApplicationUserRel.setApplicationId(application.getId());
        rescueApplicationUserRel.setUserId(application.getUserId());
        rescueApplicationUserRelService.save(rescueApplicationUserRel);
    }

    @NotNull
    private static RescueApplication getRescueApplication(RescueApplicationDto dto) {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        RescueApplication application = new RescueApplication();
        application.setMode(dto.getMode());
        application.setUserId(Long.parseLong(id));
        application.setName(dto.getName());
        application.setContactName(dto.getContactName());
        application.setPhone(dto.getPhone());
        application.setWechat(dto.getWechat());
        application.setCity(dto.getCity());
        application.setAddress(dto.getAddress());
        application.setIntro(dto.getIntro());

        if (dto.getMode().equals("create")) {
            application.setFoundYear(0);
            application.setAnimalCount(0);
            application.setVenueType("");
        } else if (dto.getMode().equals("join")) {
            application.setFoundYear(dto.getFoundYear());
            application.setAnimalCount(dto.getAnimalCount());
            application.setVenueType(dto.getVenueType());
        }
        return application;
    }

    @Override
    public List<RescueApplicationVo> getShelterApplicationListForChart(StationQueryDto dto) {
        Page<RescueApplication> pageQuery = new Page<>(dto.getPageNum(), dto.getPageSize());

        List<RescueApplication> rescueApplications = list(pageQuery, new LambdaQueryWrapper<RescueApplication>()
                .like(StrUtil.isNotBlank(dto.getName()), RescueApplication::getName, dto.getName())
                .eq(StrUtil.isNotBlank(dto.getCity()), RescueApplication::getCity, dto.getCity())
                .eq(StrUtil.isNotBlank(dto.getType()), RescueApplication::getMode, dto.getType())
                .eq(StrUtil.isNotBlank(dto.getStatus()), RescueApplication::getStatus, dto.getStatus())
        );

        List<Long> ids = new ArrayList<>();
        rescueApplications.forEach(rescueApplication -> {
            ids.add(rescueApplication.getUserId());
        });

        if (ids.isEmpty()) return List.of();

        List<SysUser> sysUsers = sysUserService.listByIds(ids);
        Map<Long, String> map = new HashMap<>();
        sysUsers.forEach(sysUser -> {
            map.put(sysUser.getId(), sysUser.getNickname());
        });

        List<RescueApplicationVo> vos = new ArrayList<>();
        rescueApplications.forEach(rescueApplication -> {
            RescueApplicationVo vo = new RescueApplicationVo();
            vo.setId(rescueApplication.getId());
            vo.setName(rescueApplication.getName());
            vo.setApplicant(map.get(rescueApplication.getUserId()));
            vo.setMode(rescueApplication.getMode());
            vo.setCity(rescueApplication.getCity());
            vo.setStatus(rescueApplication.getStatus());
            vo.setCreateAt(rescueApplication.getCreatedAt());
            vos.add(vo);
        });

        if (vos.isEmpty()) return List.of();

        return vos;
    }

    @Override
    public RescueApplication getShelterApplicationDetail(Integer id) {
        RescueApplication application = getById(id);

        Long userId = application.getUserId();
        SysUser user = sysUserService.getById(userId);

        RescueApplicationVo.RescueApplicationDetailVo vo = new RescueApplicationVo.RescueApplicationDetailVo();
        BeanUtil.copyProperties(application, vo);
        vo.setApplicantName(user.getNickname());

        return vo;
    }

    @Override
    public StationCardDataVo.StationApplicationManageCardDataVo getShelterApplicationCardData() {
        // 总申请数
        long total = count();
        // 待处理申请数
        long pending = count(new LambdaQueryWrapper<RescueApplication>()
                .eq(RescueApplication::getStatus, "pending"));
        // 审核通过申请数
        long passed = count(new LambdaQueryWrapper<RescueApplication>()
                .eq(RescueApplication::getStatus, "passed"));
        // 审核未通过申请数
        long rejected = count(new LambdaQueryWrapper<RescueApplication>()
                .eq(RescueApplication::getStatus, "rejected"));

        StationCardDataVo.StationApplicationManageCardDataVo vo = new StationCardDataVo.StationApplicationManageCardDataVo();
        vo.setTotalApplications(total);
        vo.setPendingApplications(pending);
        vo.setPassedApplications(passed);
        vo.setRejectedApplications(rejected);
        return vo;
    }

    @Override
    public void approveRescueApplication(ReviewResultDto dto) {
        Long id = dto.getId();
        String status = dto.getStatus();
        String remark = dto.getRemark();

        update(new LambdaUpdateWrapper<RescueApplication>()
                .eq(id != null, RescueApplication::getId, id)
                .set(StrUtil.isNotBlank(status),RescueApplication::getStatus, status)
                .set(StrUtil.isNotBlank(remark), RescueApplication::getReviewRemark, remark.trim())
        );
    }
}
