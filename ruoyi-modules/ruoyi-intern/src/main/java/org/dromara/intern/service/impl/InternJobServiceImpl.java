package org.dromara.intern.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import org.dromara.intern.domain.InternJob;
import org.dromara.intern.domain.InternTag;
import org.dromara.intern.domain.bo.InternBizTagBindBo;
import org.dromara.intern.domain.bo.InternJobBo;
import org.dromara.intern.domain.vo.InternJobVo;
import org.dromara.intern.domain.vo.InternTagVo;
import org.dromara.intern.mapper.InternBizTagRelMapper;
import org.dromara.intern.mapper.InternCompanyMapper;
import org.dromara.intern.mapper.InternJobMapper;
import org.dromara.intern.mapper.InternTagMapper;
import org.dromara.intern.service.IInternJobService;
import org.dromara.intern.service.IInternTagService;
import org.dromara.intern.support.InternPermissionHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 实习岗位Service业务层处理
 *
 * @author Codex
 * @date 2026-06-01
 */
@RequiredArgsConstructor
@Service
public class InternJobServiceImpl implements IInternJobService {

    private static final Set<String> ALLOW_JOB_STATUS = Set.of("open", "paused", "closed");

    private final InternJobMapper baseMapper;
    private final InternCompanyMapper internCompanyMapper;
    private final IInternTagService internTagService;
    private final InternBizTagRelMapper bizTagRelMapper;
    private final InternTagMapper internTagMapper;

    @Override
    public InternJobVo queryById(Long id) {
        InternJobVo vo = baseMapper.selectJobById(id);
        if (vo != null) {
            InternPermissionHelper.checkOwner(vo.getCreateBy(), "无权限访问该岗位数据");
        }
        fillTags(vo);
        return vo;
    }

    @Override
    public TableDataInfo<InternJobVo> queryPageList(InternJobBo bo, PageQuery pageQuery) {
        QueryWrapper<InternJob> queryWrapper = buildQueryWrapper(bo);
        Page<InternJobVo> result = baseMapper.selectJobPage(pageQuery.build(), queryWrapper);
        fillTags(result.getRecords());
        return TableDataInfo.build(result);
    }

    @Override
    public List<InternJobVo> queryList(InternJobBo bo) {
        List<InternJobVo> list = baseMapper.selectJobList(buildQueryWrapper(bo));
        fillTags(list);
        return list;
    }

    private QueryWrapper<InternJob> buildQueryWrapper(InternJobBo bo) {
        Map<String, Object> params = bo.getParams();
        QueryWrapper<InternJob> qw = Wrappers.query();
        qw.eq("j.del_flag", "0");
        qw.like(StringUtils.isNotBlank(bo.getJobName()), "j.job_name", bo.getJobName());
        qw.eq(bo.getCompanyId() != null, "j.company_id", bo.getCompanyId());
        qw.eq(StringUtils.isNotBlank(bo.getCity()), "j.city", bo.getCity());
        qw.eq(StringUtils.isNotBlank(bo.getJobStatus()), "j.job_status", bo.getJobStatus());
        qw.like(StringUtils.isNotBlank(bo.getTechStack()), "j.tech_stack", bo.getTechStack());
        qw.eq(StringUtils.isNotBlank(bo.getJobType()), "j.job_type", bo.getJobType());
        if (!InternPermissionHelper.isAdmin()) {
            qw.eq("j.create_by", InternPermissionHelper.getUserId());
        }
        qw.between(params.get("beginDeadlineTime") != null && params.get("endDeadlineTime") != null,
            "j.deadline_time", params.get("beginDeadlineTime"), params.get("endDeadlineTime"));
        qw.orderByDesc("j.create_time");
        return qw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(InternJobBo bo) {
        InternJob add = MapstructUtils.convert(bo, InternJob.class);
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
    public Boolean updateByBo(InternJobBo bo) {
        InternJob old = baseMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("岗位不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限修改该岗位数据");
        InternJob update = MapstructUtils.convert(bo, InternJob.class);
        validEntityBeforeSave(update, old.getCreateBy());
        boolean flag = baseMapper.updateById(update) > 0;
        if (flag) {
            bindTags(update.getId(), bo.getTagIds());
        }
        return flag;
    }

    /**
     * 保存前校验数据。
     */
    private void validEntityBeforeSave(InternJob entity, Long ownerId) {
        if (entity == null) {
            throw new ServiceException("岗位数据不能为空");
        }
        if (StringUtils.isBlank(entity.getJobStatus())) {
            entity.setJobStatus("open");
        }
        if (!ALLOW_JOB_STATUS.contains(entity.getJobStatus())) {
            throw new ServiceException("岗位状态不合法");
        }
        if (entity.getCompanyId() == null) {
            throw new ServiceException("公司不能为空");
        }
        InternCompany company = internCompanyMapper.selectById(entity.getCompanyId());
        if (company == null) {
            throw new ServiceException("关联公司不存在或已删除");
        }
        InternPermissionHelper.checkOwner(company.getCreateBy(), "无权限使用该公司数据");
        BigDecimal salaryMin = entity.getSalaryMin();
        BigDecimal salaryMax = entity.getSalaryMax();
        if (salaryMin != null && salaryMax != null && salaryMin.compareTo(salaryMax) > 0) {
            throw new ServiceException("薪资下限不能大于薪资上限");
        }
        QueryWrapper<InternJob> qw = Wrappers.query();
        qw.eq("company_id", entity.getCompanyId());
        qw.eq("job_name", entity.getJobName());
        qw.eq("create_by", ownerId);
        qw.eq(StringUtils.isNotBlank(entity.getCity()), "city", entity.getCity());
        qw.ne(entity.getId() != null, "id", entity.getId());
        if (baseMapper.exists(qw)) {
            throw new ServiceException("该公司下已存在同名岗位");
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<InternJob> list = baseMapper.selectByIds(ids);
        if (isValid && list.size() != ids.size()) {
            throw new ServiceException("存在无效岗位数据，无法删除");
        }
        if (!InternPermissionHelper.isAdmin()) {
            list.forEach(item -> InternPermissionHelper.checkOwner(item.getCreateBy(), "无权限删除该岗位数据"));
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    private void fillTags(List<InternJobVo> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> jobIds = list.stream()
            .map(InternJobVo::getId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        if (jobIds.isEmpty()) {
            return;
        }
        LambdaQueryWrapper<InternBizTagRel> relLqw = Wrappers.lambdaQuery();
        relLqw.eq(InternBizTagRel::getBizType, InternTagServiceImpl.BIZ_JOB);
        relLqw.in(InternBizTagRel::getBizId, jobIds);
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

    private void fillTags(InternJobVo vo) {
        if (vo == null || vo.getId() == null) {
            return;
        }
        vo.setTags(internTagService.queryByBiz(InternTagServiceImpl.BIZ_JOB, vo.getId()));
    }

    private void bindTags(Long jobId, List<Long> tagIds) {
        InternBizTagBindBo bindBo = new InternBizTagBindBo();
        bindBo.setBizType(InternTagServiceImpl.BIZ_JOB);
        bindBo.setBizId(jobId);
        bindBo.setTagIds(tagIds);
        internTagService.bindBizTags(bindBo);
    }

}
