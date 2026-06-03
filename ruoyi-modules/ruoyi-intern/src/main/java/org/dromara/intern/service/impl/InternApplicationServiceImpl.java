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
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.intern.domain.InternApplication;
import org.dromara.intern.domain.InternApplicationStatusLog;
import org.dromara.intern.domain.InternCompany;
import org.dromara.intern.domain.InternJob;
import org.dromara.intern.domain.InternResume;
import org.dromara.intern.domain.bo.InternApplicationBo;
import org.dromara.intern.domain.bo.InternApplicationStatusBo;
import org.dromara.intern.domain.vo.InternApplicationStatusLogVo;
import org.dromara.intern.domain.vo.InternApplicationVo;
import org.dromara.intern.mapper.InternApplicationMapper;
import org.dromara.intern.mapper.InternApplicationStatusLogMapper;
import org.dromara.intern.mapper.InternCompanyMapper;
import org.dromara.intern.mapper.InternJobMapper;
import org.dromara.intern.mapper.InternResumeMapper;
import org.dromara.intern.service.IInternApplicationService;
import org.dromara.intern.support.InternPermissionHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 投递记录Service业务层处理
 *
 * @author Codex
 * @date 2026-06-01
 */
@RequiredArgsConstructor
@Service
public class InternApplicationServiceImpl implements IInternApplicationService {

    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPLIED = "applied";
    public static final String STATUS_WRITTEN = "written";
    public static final String STATUS_INTERVIEW = "interview";
    public static final String STATUS_OFFER = "offer";
    public static final String STATUS_REJECTED = "rejected";
    public static final String STATUS_ABANDONED = "abandoned";
    private static final String PRIORITY_HIGH = "high";
    private static final String PRIORITY_MEDIUM = "medium";
    private static final String PRIORITY_LOW = "low";

    private static final Set<String> ALLOW_STATUS = Set.of(
        STATUS_PENDING,
        STATUS_APPLIED,
        STATUS_WRITTEN,
        STATUS_INTERVIEW,
        STATUS_OFFER,
        STATUS_REJECTED,
        STATUS_ABANDONED
    );
    private static final Set<String> ALLOW_PRIORITY = Set.of(PRIORITY_HIGH, PRIORITY_MEDIUM, PRIORITY_LOW);

    private final InternApplicationMapper baseMapper;
    private final InternApplicationStatusLogMapper statusLogMapper;
    private final InternCompanyMapper internCompanyMapper;
    private final InternJobMapper internJobMapper;
    private final InternResumeMapper internResumeMapper;

    @Override
    public InternApplicationVo queryById(Long id) {
        InternApplicationVo vo = baseMapper.selectApplicationById(id);
        if (vo != null) {
            InternPermissionHelper.checkOwner(vo.getCreateBy(), "无权限访问该投递记录");
        }
        return vo;
    }

    @Override
    public TableDataInfo<InternApplicationVo> queryPageList(InternApplicationBo bo, PageQuery pageQuery) {
        QueryWrapper<InternApplication> queryWrapper = buildQueryWrapper(bo);
        Page<InternApplicationVo> result = baseMapper.selectApplicationPage(pageQuery.build(), queryWrapper);
        return TableDataInfo.build(result);
    }

    @Override
    public List<InternApplicationVo> queryList(InternApplicationBo bo) {
        return baseMapper.selectApplicationList(buildQueryWrapper(bo));
    }

    @Override
    public List<InternApplicationStatusLogVo> queryStatusLogs(Long applicationId) {
        queryById(applicationId);
        LambdaQueryWrapper<InternApplicationStatusLog> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternApplicationStatusLog::getApplicationId, applicationId);
        lqw.orderByDesc(InternApplicationStatusLog::getChangeTime);
        return statusLogMapper.selectVoList(lqw);
    }

    private QueryWrapper<InternApplication> buildQueryWrapper(InternApplicationBo bo) {
        Map<String, Object> params = bo.getParams();
        QueryWrapper<InternApplication> qw = Wrappers.query();
        qw.eq("a.del_flag", "0");
        qw.eq(bo.getCompanyId() != null, "a.company_id", bo.getCompanyId());
        qw.eq(bo.getJobId() != null, "a.job_id", bo.getJobId());
        qw.eq(bo.getResumeId() != null, "a.resume_id", bo.getResumeId());
        qw.eq(StringUtils.isNotBlank(bo.getCurrentStatus()), "a.current_status", bo.getCurrentStatus());
        qw.eq(StringUtils.isNotBlank(bo.getApplyChannel()), "a.apply_channel", bo.getApplyChannel());
        qw.eq(StringUtils.isNotBlank(bo.getPriority()), "a.priority", bo.getPriority());
        if (!InternPermissionHelper.isAdmin()) {
            qw.eq("a.create_by", InternPermissionHelper.getUserId());
        }
        qw.between(params.get("beginApplyTime") != null && params.get("endApplyTime") != null,
            "a.apply_time", params.get("beginApplyTime"), params.get("endApplyTime"));
        qw.orderByDesc("a.apply_time");
        qw.orderByDesc("a.create_time");
        return qw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(InternApplicationBo bo) {
        InternApplication add = MapstructUtils.convert(bo, InternApplication.class);
        validEntityBeforeSave(add);
        checkDuplicateApplication(add, InternPermissionHelper.getUserId());
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
            recordStatusLog(add.getId(), null, add.getCurrentStatus(), "创建投递记录", null);
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(InternApplicationBo bo) {
        InternApplication update = MapstructUtils.convert(bo, InternApplication.class);
        InternApplication old = baseMapper.selectById(update.getId());
        if (old == null) {
            throw new ServiceException("投递记录不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限修改该投递记录");
        validEntityBeforeSave(update);
        if (!old.getJobId().equals(update.getJobId())) {
            checkDuplicateApplication(update, old.getCreateBy());
        }
        boolean flag = baseMapper.updateById(update) > 0;
        if (flag && !StringUtils.equals(old.getCurrentStatus(), update.getCurrentStatus())) {
            recordStatusLog(update.getId(), old.getCurrentStatus(), update.getCurrentStatus(), "编辑投递状态", null);
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean changeStatus(InternApplicationStatusBo bo) {
        validateStatus(bo.getToStatus());
        InternApplication old = baseMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("投递记录不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限流转该投递记录状态");
        if (StringUtils.equals(old.getCurrentStatus(), bo.getToStatus())) {
            return true;
        }
        InternApplication update = new InternApplication();
        update.setId(bo.getId());
        update.setCurrentStatus(bo.getToStatus());
        boolean flag = baseMapper.updateById(update) > 0;
        if (flag) {
            recordStatusLog(bo.getId(), old.getCurrentStatus(), bo.getToStatus(), bo.getChangeReason(), bo.getNote());
        }
        return flag;
    }

    private void validEntityBeforeSave(InternApplication entity) {
        if (entity == null) {
            throw new ServiceException("投递记录数据不能为空");
        }
        if (StringUtils.isBlank(entity.getCurrentStatus())) {
            entity.setCurrentStatus(STATUS_PENDING);
        }
        validateStatus(entity.getCurrentStatus());
        if (StringUtils.isBlank(entity.getPriority())) {
            entity.setPriority(PRIORITY_MEDIUM);
        }
        if (!ALLOW_PRIORITY.contains(entity.getPriority())) {
            throw new ServiceException("投递优先级不合法");
        }
        InternCompany company = internCompanyMapper.selectById(entity.getCompanyId());
        if (company == null) {
            throw new ServiceException("关联公司不存在或已删除");
        }
        InternPermissionHelper.checkOwner(company.getCreateBy(), "无权限使用该公司数据");
        InternJob job = internJobMapper.selectById(entity.getJobId());
        if (job == null) {
            throw new ServiceException("关联岗位不存在或已删除");
        }
        InternPermissionHelper.checkOwner(job.getCreateBy(), "无权限使用该岗位数据");
        if (!entity.getCompanyId().equals(job.getCompanyId())) {
            throw new ServiceException("岗位不属于所选公司");
        }
        if (entity.getResumeId() != null) {
            InternResume resume = internResumeMapper.selectById(entity.getResumeId());
            if (resume == null) {
                throw new ServiceException("关联简历版本不存在或已删除");
            }
            InternPermissionHelper.checkOwner(resume.getCreateBy(), "无权限使用该简历版本");
        }
    }

    private void checkDuplicateApplication(InternApplication entity, Long ownerId) {
        LambdaQueryWrapper<InternApplication> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternApplication::getJobId, entity.getJobId());
        lqw.eq(InternApplication::getCreateBy, ownerId);
        lqw.ne(entity.getId() != null, InternApplication::getId, entity.getId());
        if (baseMapper.exists(lqw)) {
            throw new ServiceException("同一用户不能对同一岗位重复投递");
        }
    }

    private void validateStatus(String status) {
        if (!ALLOW_STATUS.contains(status)) {
            throw new ServiceException("投递状态不合法");
        }
    }

    private void recordStatusLog(Long applicationId, String fromStatus, String toStatus, String changeReason, String note) {
        InternApplicationStatusLog log = new InternApplicationStatusLog();
        log.setApplicationId(applicationId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setChangeTime(new Date());
        log.setOperatorId(LoginHelper.getUserId());
        log.setChangeReason(changeReason);
        log.setNote(note);
        statusLogMapper.insert(log);
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<InternApplication> list = baseMapper.selectByIds(ids);
        if (isValid && list.size() != ids.size()) {
            throw new ServiceException("存在无效投递记录数据，无法删除");
        }
        if (!InternPermissionHelper.isAdmin()) {
            list.forEach(item -> InternPermissionHelper.checkOwner(item.getCreateBy(), "无权限删除该投递记录"));
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

}
