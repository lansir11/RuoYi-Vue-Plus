package org.dromara.intern.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.InternApplication;
import org.dromara.intern.domain.InternInterview;
import org.dromara.intern.domain.bo.InternApplicationStatusBo;
import org.dromara.intern.domain.bo.InternInterviewBo;
import org.dromara.intern.domain.vo.InternInterviewVo;
import org.dromara.intern.mapper.InternApplicationMapper;
import org.dromara.intern.mapper.InternInterviewMapper;
import org.dromara.intern.service.IInternApplicationService;
import org.dromara.intern.service.IInternInterviewService;
import org.dromara.intern.support.InternPermissionHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 面试记录Service业务层处理
 *
 * @author Codex
 * @date 2026-06-01
 */
@RequiredArgsConstructor
@Service
public class InternInterviewServiceImpl implements IInternInterviewService {

    private static final String RESULT_PASS = "pass";
    private static final Set<String> ALLOW_RESULT = Set.of("pending", RESULT_PASS, "fail", "cancel");
    private static final Set<String> ALLOW_TYPE = Set.of("tech", "hr", "written", "manager", "other");

    private final InternInterviewMapper baseMapper;
    private final InternApplicationMapper internApplicationMapper;
    private final IInternApplicationService internApplicationService;

    @Override
    public InternInterviewVo queryById(Long id) {
        InternInterviewVo vo = baseMapper.selectInterviewById(id);
        if (vo != null) {
            InternPermissionHelper.checkOwner(vo.getCreateBy(), "无权限访问该面试记录");
        }
        return vo;
    }

    @Override
    public TableDataInfo<InternInterviewVo> queryPageList(InternInterviewBo bo, PageQuery pageQuery) {
        QueryWrapper<InternInterview> queryWrapper = buildQueryWrapper(bo);
        Page<InternInterviewVo> result = baseMapper.selectInterviewPage(pageQuery.build(), queryWrapper);
        return TableDataInfo.build(result);
    }

    @Override
    public List<InternInterviewVo> queryList(InternInterviewBo bo) {
        return baseMapper.selectInterviewList(buildQueryWrapper(bo));
    }

    @Override
    public List<InternInterviewVo> queryByApplicationId(Long applicationId) {
        InternApplication application = internApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new ServiceException("投递记录不存在或已删除");
        }
        InternPermissionHelper.checkOwner(application.getCreateBy(), "无权限访问该投递记录的面试历史");
        InternInterviewBo bo = new InternInterviewBo();
        bo.setApplicationId(applicationId);
        return queryList(bo);
    }

    private QueryWrapper<InternInterview> buildQueryWrapper(InternInterviewBo bo) {
        Map<String, Object> params = bo.getParams();
        QueryWrapper<InternInterview> qw = Wrappers.query();
        qw.eq("i.del_flag", "0");
        qw.eq(bo.getApplicationId() != null, "i.application_id", bo.getApplicationId());
        qw.eq(bo.getRoundNo() != null, "i.round_no", bo.getRoundNo());
        qw.eq(StringUtils.isNotBlank(bo.getInterviewType()), "i.interview_type", bo.getInterviewType());
        qw.eq(StringUtils.isNotBlank(bo.getResult()), "i.result", bo.getResult());
        qw.like(StringUtils.isNotBlank(bo.getInterviewer()), "i.interviewer", bo.getInterviewer());
        if (!InternPermissionHelper.isAdmin()) {
            qw.eq("i.create_by", InternPermissionHelper.getUserId());
        }
        qw.between(params.get("beginInterviewTime") != null && params.get("endInterviewTime") != null,
            "i.interview_time", params.get("beginInterviewTime"), params.get("endInterviewTime"));
        qw.orderByAsc("i.interview_time");
        qw.orderByAsc("i.round_no");
        qw.orderByDesc("i.create_time");
        return qw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(InternInterviewBo bo) {
        InternInterview add = MapstructUtils.convert(bo, InternInterview.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
            syncApplicationStatusWhenPassed(add);
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(InternInterviewBo bo) {
        InternInterview update = MapstructUtils.convert(bo, InternInterview.class);
        InternInterview old = baseMapper.selectById(update.getId());
        if (old == null) {
            throw new ServiceException("面试记录不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限修改该面试记录");
        validEntityBeforeSave(update);
        boolean flag = baseMapper.updateById(update) > 0;
        if (flag && !RESULT_PASS.equals(old.getResult()) && RESULT_PASS.equals(update.getResult())) {
            syncApplicationStatusWhenPassed(update);
        }
        return flag;
    }

    private void validEntityBeforeSave(InternInterview entity) {
        if (entity == null) {
            throw new ServiceException("面试记录数据不能为空");
        }
        if (entity.getApplicationId() == null) {
            throw new ServiceException("投递记录不能为空");
        }
        InternApplication application = internApplicationMapper.selectById(entity.getApplicationId());
        if (application == null) {
            throw new ServiceException("关联投递记录不存在或已删除");
        }
        InternPermissionHelper.checkOwner(application.getCreateBy(), "无权限使用该投递记录");
        if (entity.getRoundNo() == null || entity.getRoundNo() < 1) {
            throw new ServiceException("面试轮次必须大于0");
        }
        if (StringUtils.isNotBlank(entity.getInterviewType()) && !ALLOW_TYPE.contains(entity.getInterviewType())) {
            throw new ServiceException("面试类型不合法");
        }
        if (StringUtils.isBlank(entity.getResult())) {
            entity.setResult("pending");
        }
        if (StringUtils.isNotBlank(entity.getResult()) && !ALLOW_RESULT.contains(entity.getResult())) {
            throw new ServiceException("面试结果不合法");
        }
    }

    private void syncApplicationStatusWhenPassed(InternInterview interview) {
        if (!RESULT_PASS.equals(interview.getResult())) {
            return;
        }
        InternApplication application = internApplicationMapper.selectById(interview.getApplicationId());
        if (application == null || StringUtils.equals(application.getCurrentStatus(), InternApplicationServiceImpl.STATUS_INTERVIEW)) {
            return;
        }
        if (StringUtils.equalsAny(application.getCurrentStatus(),
            InternApplicationServiceImpl.STATUS_OFFER,
            InternApplicationServiceImpl.STATUS_REJECTED,
            InternApplicationServiceImpl.STATUS_ABANDONED)) {
            return;
        }
        InternApplicationStatusBo statusBo = new InternApplicationStatusBo();
        statusBo.setId(interview.getApplicationId());
        statusBo.setToStatus(InternApplicationServiceImpl.STATUS_INTERVIEW);
        statusBo.setChangeReason("面试结果通过，自动更新投递状态");
        statusBo.setNote("面试记录ID：" + interview.getId());
        internApplicationService.changeStatus(statusBo);
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<InternInterview> list = baseMapper.selectByIds(ids);
        if (isValid && list.size() != ids.size()) {
            throw new ServiceException("存在无效面试记录数据，无法删除");
        }
        if (!InternPermissionHelper.isAdmin()) {
            list.forEach(item -> InternPermissionHelper.checkOwner(item.getCreateBy(), "无权限删除该面试记录"));
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

}
