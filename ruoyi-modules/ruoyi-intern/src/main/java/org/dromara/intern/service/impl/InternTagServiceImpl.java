package org.dromara.intern.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.InternApplication;
import org.dromara.intern.domain.InternBizTagRel;
import org.dromara.intern.domain.InternCompany;
import org.dromara.intern.domain.InternJob;
import org.dromara.intern.domain.InternTag;
import org.dromara.intern.domain.bo.InternBizTagBindBo;
import org.dromara.intern.domain.bo.InternTagBo;
import org.dromara.intern.domain.vo.InternTagVo;
import org.dromara.intern.mapper.InternApplicationMapper;
import org.dromara.intern.mapper.InternBizTagRelMapper;
import org.dromara.intern.mapper.InternCompanyMapper;
import org.dromara.intern.mapper.InternJobMapper;
import org.dromara.intern.mapper.InternTagMapper;
import org.dromara.intern.service.IInternTagService;
import org.dromara.intern.support.InternPermissionHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 标签Service业务层处理
 *
 * @author Codex
 * @date 2026-06-02
 */
@RequiredArgsConstructor
@Service
public class InternTagServiceImpl implements IInternTagService {

    public static final String BIZ_COMPANY = "company";
    public static final String BIZ_JOB = "job";
    public static final String BIZ_APPLICATION = "application";

    private static final Set<String> ALLOW_TAG_TYPE = Set.of(BIZ_COMPANY, BIZ_JOB, BIZ_APPLICATION);
    private static final Set<String> ALLOW_STATUS = Set.of("0", "1");

    private final InternTagMapper baseMapper;
    private final InternBizTagRelMapper bizTagRelMapper;
    private final InternCompanyMapper internCompanyMapper;
    private final InternJobMapper internJobMapper;
    private final InternApplicationMapper internApplicationMapper;

    @Override
    public InternTagVo queryById(Long id) {
        InternTagVo vo = baseMapper.selectVoById(id);
        if (vo != null) {
            InternPermissionHelper.checkOwner(vo.getCreateBy(), "无权限访问该标签");
        }
        return vo;
    }

    @Override
    public TableDataInfo<InternTagVo> queryPageList(InternTagBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<InternTag> lqw = buildQueryWrapper(bo);
        Page<InternTagVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<InternTagVo> queryList(InternTagBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<InternTag> buildQueryWrapper(InternTagBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<InternTag> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getTagName()), InternTag::getTagName, bo.getTagName());
        lqw.eq(StringUtils.isNotBlank(bo.getTagType()), InternTag::getTagType, bo.getTagType());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), InternTag::getStatus, bo.getStatus());
        if (!InternPermissionHelper.isAdmin()) {
            lqw.eq(InternTag::getCreateBy, InternPermissionHelper.getUserId());
        }
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
            InternTag::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        lqw.orderByAsc(InternTag::getSort);
        lqw.orderByDesc(InternTag::getCreateTime);
        return lqw;
    }

    @Override
    public List<InternTagVo> queryByBiz(String bizType, Long bizId) {
        validateBizType(bizType);
        if (bizId == null) {
            throw new ServiceException("业务ID不能为空");
        }
        checkBizOwner(bizType, bizId, "无权限访问该业务对象标签");
        LambdaQueryWrapper<InternBizTagRel> relLqw = Wrappers.lambdaQuery();
        relLqw.eq(InternBizTagRel::getBizType, bizType);
        relLqw.eq(InternBizTagRel::getBizId, bizId);
        List<Long> tagIds = bizTagRelMapper.selectList(relLqw).stream()
            .map(InternBizTagRel::getTagId)
            .collect(Collectors.toList());
        if (CollUtil.isEmpty(tagIds)) {
            return List.of();
        }
        LambdaQueryWrapper<InternTag> tagLqw = Wrappers.lambdaQuery();
        tagLqw.in(InternTag::getId, tagIds);
        tagLqw.eq(InternTag::getStatus, "0");
        if (!InternPermissionHelper.isAdmin()) {
            tagLqw.eq(InternTag::getCreateBy, InternPermissionHelper.getUserId());
        }
        tagLqw.orderByAsc(InternTag::getSort);
        return baseMapper.selectVoList(tagLqw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean bindBizTags(InternBizTagBindBo bo) {
        validateBizType(bo.getBizType());
        checkBizOwner(bo.getBizType(), bo.getBizId(), "无权限绑定该业务对象标签");
        LambdaQueryWrapper<InternBizTagRel> relLqw = Wrappers.lambdaQuery();
        relLqw.eq(InternBizTagRel::getBizType, bo.getBizType());
        relLqw.eq(InternBizTagRel::getBizId, bo.getBizId());
        bizTagRelMapper.delete(relLqw);
        if (CollUtil.isEmpty(bo.getTagIds())) {
            return true;
        }
        List<Long> tagIds = bo.getTagIds().stream().distinct().collect(Collectors.toList());
        validateTagsForBiz(bo.getBizType(), tagIds);
        for (Long tagId : tagIds) {
            InternBizTagRel rel = new InternBizTagRel();
            rel.setBizType(bo.getBizType());
            rel.setBizId(bo.getBizId());
            rel.setTagId(tagId);
            bizTagRelMapper.insert(rel);
        }
        return true;
    }

    @Override
    public Boolean insertByBo(InternTagBo bo) {
        InternTag add = MapstructUtils.convert(bo, InternTag.class);
        validEntityBeforeSave(add, InternPermissionHelper.getUserId());
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(InternTagBo bo) {
        InternTag old = baseMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("标签不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限修改该标签");
        InternTag update = MapstructUtils.convert(bo, InternTag.class);
        validEntityBeforeSave(update, old.getCreateBy());
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(InternTag entity, Long ownerId) {
        if (entity == null) {
            throw new ServiceException("标签数据不能为空");
        }
        validateBizType(entity.getTagType());
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getSort() < 0) {
            throw new ServiceException("标签排序不能小于0");
        }
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus("0");
        }
        if (!ALLOW_STATUS.contains(entity.getStatus())) {
            throw new ServiceException("标签状态不合法");
        }
        LambdaQueryWrapper<InternTag> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternTag::getTagName, entity.getTagName());
        lqw.eq(InternTag::getTagType, entity.getTagType());
        lqw.eq(InternTag::getCreateBy, ownerId);
        lqw.ne(entity.getId() != null, InternTag::getId, entity.getId());
        if (baseMapper.exists(lqw)) {
            throw new ServiceException("同类型下标签名称已存在");
        }
    }

    private void validateTagsForBiz(String bizType, List<Long> tagIds) {
        List<InternTag> tags = baseMapper.selectByIds(tagIds);
        if (tags.size() != new HashSet<>(tagIds).size()) {
            throw new ServiceException("存在无效标签，无法绑定");
        }
        for (InternTag tag : tags) {
            InternPermissionHelper.checkOwner(tag.getCreateBy(), "无权限使用该标签");
            if (!StringUtils.equals(tag.getTagType(), bizType)) {
                throw new ServiceException("标签类型与业务类型不匹配");
            }
        }
    }

    private void validateBizType(String bizType) {
        if (!ALLOW_TAG_TYPE.contains(bizType)) {
            throw new ServiceException("标签类型不合法");
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<InternTag> list = baseMapper.selectByIds(ids);
        if (isValid && list.size() != ids.size()) {
            throw new ServiceException("存在无效标签数据，无法删除");
        }
        if (isValid) {
            LambdaQueryWrapper<InternBizTagRel> relLqw = Wrappers.lambdaQuery();
            relLqw.in(InternBizTagRel::getTagId, ids);
            if (bizTagRelMapper.exists(relLqw)) {
                throw new ServiceException("标签已被绑定，无法删除");
            }
        }
        if (!InternPermissionHelper.isAdmin()) {
            list.forEach(item -> InternPermissionHelper.checkOwner(item.getCreateBy(), "无权限删除该标签"));
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    private void checkBizOwner(String bizType, Long bizId, String message) {
        switch (bizType) {
            case BIZ_COMPANY -> {
                InternCompany company = internCompanyMapper.selectById(bizId);
                if (company == null) {
                    throw new ServiceException("公司不存在或已删除");
                }
                InternPermissionHelper.checkOwner(company.getCreateBy(), message);
            }
            case BIZ_JOB -> {
                InternJob job = internJobMapper.selectById(bizId);
                if (job == null) {
                    throw new ServiceException("岗位不存在或已删除");
                }
                InternPermissionHelper.checkOwner(job.getCreateBy(), message);
            }
            case BIZ_APPLICATION -> {
                InternApplication application = internApplicationMapper.selectById(bizId);
                if (application == null) {
                    throw new ServiceException("投递记录不存在或已删除");
                }
                InternPermissionHelper.checkOwner(application.getCreateBy(), message);
            }
            default -> throw new ServiceException("标签业务类型不合法");
        }
    }

}
