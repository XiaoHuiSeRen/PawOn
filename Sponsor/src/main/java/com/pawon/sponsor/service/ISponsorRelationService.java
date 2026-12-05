package com.pawon.sponsor.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.common.domain.PageQuery;
import com.pawon.sponsor.domain.SponsorRelation;

import java.util.List;


/**
 * <p>
 * 助养关系表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-26
 */
public interface ISponsorRelationService extends IService<SponsorRelation> {

    List<SponsorRelation> getList(PageQuery pageQuery);
}
