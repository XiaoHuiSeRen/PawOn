package com.pawon.aid.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

import com.pawon.aid.domain.AnimalReportUser;
import com.pawon.aid.mapper.AnimalReportUserMapper;
import com.pawon.aid.service.IAnimalReportUserService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 援助请求用户关联表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-18
 */
@Service
public class AnimalReportUserServiceImpl extends ServiceImpl<AnimalReportUserMapper, AnimalReportUser> implements IAnimalReportUserService {

}
