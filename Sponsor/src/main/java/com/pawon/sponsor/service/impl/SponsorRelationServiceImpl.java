package com.pawon.sponsor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.common.domain.PageQuery;
import com.pawon.sponsor.domain.SponsorRelation;
import com.pawon.sponsor.mapper.SponsorRelationMapper;
import com.pawon.sponsor.service.ISponsorRelationService;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 助养关系表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
@Service
public class SponsorRelationServiceImpl extends ServiceImpl<SponsorRelationMapper, SponsorRelation> implements ISponsorRelationService {

    @Override
    public List<SponsorRelation> getList(PageQuery pageQuery) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        Page<SponsorRelation> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        List<SponsorRelation> sponsorRelations = list(page, new LambdaQueryWrapper<SponsorRelation>()
                .eq(SponsorRelation::getUserId, Long.parseLong(userId))
        );

        if (sponsorRelations.isEmpty()) return List.of();

        return sponsorRelations;
    }
}
