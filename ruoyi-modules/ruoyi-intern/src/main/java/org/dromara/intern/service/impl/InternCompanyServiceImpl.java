package org.dromara.intern.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.InternBizTagRel;
import org.dromara.intern.domain.InternCompany;
import org.dromara.intern.domain.InternTag;
import org.dromara.intern.domain.bo.InternBizTagBindBo;
import org.dromara.intern.domain.bo.InternCompanyBo;
import org.dromara.intern.domain.vo.InternCompanyVo;
import org.dromara.intern.domain.vo.InternTagVo;
import org.dromara.intern.mapper.InternBizTagRelMapper;
import org.dromara.intern.mapper.InternCompanyMapper;
import org.dromara.intern.mapper.InternTagMapper;
import org.dromara.intern.service.IInternCompanyService;
import org.dromara.intern.service.IInternTagService;
import org.dromara.intern.support.InternPermissionHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 实习投递公司Service业务层处理
 *
 * @author Codex
 * @date 2026-06-01
 */
@RequiredArgsConstructor
@Service
public class InternCompanyServiceImpl implements IInternCompanyService {

    private static final Set<String> ALLOW_STATUS = Set.of("0", "1");

    private final InternCompanyMapper baseMapper;
    private final IInternTagService internTagService;
    private final InternBizTagRelMapper bizTagRelMapper;
    private final InternTagMapper internTagMapper;

    @Override
    public InternCompanyVo queryById(Long id) {
        InternCompanyVo vo = baseMapper.selectVoById(id);
        if (vo != null) {
            InternPermissionHelper.checkOwner(vo.getCreateBy(), "无权限访问该公司数据");
        }
        fillTags(vo);
        return vo;
    }

    @Override
    public TableDataInfo<InternCompanyVo> queryPageList(InternCompanyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<InternCompany> lqw = buildQueryWrapper(bo);
        Page<InternCompanyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        fillTags(result.getRecords());
        return TableDataInfo.build(result);
    }

    @Override
    public List<InternCompanyVo> queryList(InternCompanyBo bo) {
        List<InternCompanyVo> list = baseMapper.selectVoList(buildQueryWrapper(bo));
        fillTags(list);
        return list;
    }

    private LambdaQueryWrapper<InternCompany> buildQueryWrapper(InternCompanyBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<InternCompany> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getCompanyName()), InternCompany::getCompanyName, bo.getCompanyName());
        lqw.like(StringUtils.isNotBlank(bo.getShortName()), InternCompany::getShortName, bo.getShortName());
        lqw.eq(StringUtils.isNotBlank(bo.getCompanyType()), InternCompany::getCompanyType, bo.getCompanyType());
        lqw.like(StringUtils.isNotBlank(bo.getIndustry()), InternCompany::getIndustry, bo.getIndustry());
        lqw.eq(StringUtils.isNotBlank(bo.getCity()), InternCompany::getCity, bo.getCity());
        lqw.eq(StringUtils.isNotBlank(bo.getCompanySize()), InternCompany::getCompanySize, bo.getCompanySize());
        lqw.eq(StringUtils.isNotBlank(bo.getFinancingStage()), InternCompany::getFinancingStage, bo.getFinancingStage());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), InternCompany::getStatus, bo.getStatus());
        if (!InternPermissionHelper.isAdmin()) {
            lqw.eq(InternCompany::getCreateBy, InternPermissionHelper.getUserId());
        }
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
            InternCompany::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        lqw.orderByDesc(InternCompany::getCreateTime);
        return lqw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(InternCompanyBo bo) {
        InternCompany add = MapstructUtils.convert(bo, InternCompany.class);
        validEntityBeforeSave(add, InternPermissionHelper.getUserId());
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
            bindTags(add.getId(), bo.getTagIds());
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(InternCompanyBo bo) {
        InternCompany old = baseMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("公司不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限修改该公司数据");
        InternCompany update = MapstructUtils.convert(bo, InternCompany.class);
        validEntityBeforeSave(update, old.getCreateBy());
        boolean flag = baseMapper.updateById(update) > 0;
        if (flag) {
            bindTags(update.getId(), bo.getTagIds());
        }
        return flag;
    }

    /**
     * 保存前数据校验。
     */
    private void validEntityBeforeSave(InternCompany entity, Long ownerId) {
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus("0");
        }
        if (!ALLOW_STATUS.contains(entity.getStatus())) {
            throw new ServiceException("公司状态不合法");
        }
        LambdaQueryWrapper<InternCompany> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternCompany::getCompanyName, entity.getCompanyName());
        lqw.eq(InternCompany::getCreateBy, ownerId);
        lqw.ne(entity.getId() != null, InternCompany::getId, entity.getId());
        if (baseMapper.exists(lqw)) {
            throw new ServiceException("公司名称已存在");
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<InternCompany> list = baseMapper.selectByIds(ids);
        if (isValid && list.size() != ids.size()) {
            throw new ServiceException("存在无效公司数据，无法删除");
        }
        if (!InternPermissionHelper.isAdmin()) {
            list.forEach(item -> InternPermissionHelper.checkOwner(item.getCreateBy(), "无权限删除该公司数据"));
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    private void fillTags(List<InternCompanyVo> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> companyIds = list.stream()
            .map(InternCompanyVo::getId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        if (companyIds.isEmpty()) {
            return;
        }
        LambdaQueryWrapper<InternBizTagRel> relLqw = Wrappers.lambdaQuery();
        relLqw.eq(InternBizTagRel::getBizType, InternTagServiceImpl.BIZ_COMPANY);
        relLqw.in(InternBizTagRel::getBizId, companyIds);
        List<InternBizTagRel> relList = bizTagRelMapper.selectList(relLqw);
        if (relList.isEmpty()) {
            list.forEach(item -> item.setTags(List.of()));
            return;
        }
        List<Long> tagIds = relList.stream()
            .map(InternBizTagRel::getTagId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        if (tagIds.isEmpty()) {
            list.forEach(item -> item.setTags(List.of()));
            return;
        }
        LambdaQueryWrapper<InternTag> tagLqw = Wrappers.lambdaQuery();
        tagLqw.in(InternTag::getId, tagIds);
        tagLqw.eq(InternTag::getStatus, "0");
        if (!InternPermissionHelper.isAdmin()) {
            tagLqw.eq(InternTag::getCreateBy, InternPermissionHelper.getUserId());
        }
        tagLqw.orderByAsc(InternTag::getSort);
        Map<Long, InternTagVo> tagMap = internTagMapper.selectVoList(tagLqw).stream()
            .collect(Collectors.toMap(InternTagVo::getId, Function.identity(), (left, right) -> left));
        Map<Long, List<Long>> relMap = relList.stream()
            .collect(Collectors.groupingBy(InternBizTagRel::getBizId, Collectors.mapping(InternBizTagRel::getTagId, Collectors.toList())));
        list.forEach(item -> item.setTags(relMap.getOrDefault(item.getId(), List.of()).stream()
            .map(tagMap::get)
            .filter(Objects::nonNull)
            .collect(Collectors.toList())));
    }

    private void fillTags(InternCompanyVo vo) {
        if (vo == null || vo.getId() == null) {
            return;
        }
        vo.setTags(internTagService.queryByBiz(InternTagServiceImpl.BIZ_COMPANY, vo.getId()));
    }

    private void bindTags(Long companyId, List<Long> tagIds) {
        InternBizTagBindBo bindBo = new InternBizTagBindBo();
        bindBo.setBizType(InternTagServiceImpl.BIZ_COMPANY);
        bindBo.setBizId(companyId);
        bindBo.setTagIds(tagIds);
        internTagService.bindBizTags(bindBo);
    }

}
