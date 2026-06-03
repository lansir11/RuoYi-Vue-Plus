package org.dromara.intern.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.intern.domain.InternCompany;
import org.dromara.intern.domain.InternJob;
import org.dromara.intern.domain.InternResume;
import org.dromara.intern.mapper.InternCompanyMapper;
import org.dromara.intern.mapper.InternJobMapper;
import org.dromara.intern.mapper.InternResumeMapper;

import java.util.List;

/**
 * Excel导入关联数据解析。
 *
 * @author Codex
 */
public final class InternImportResolveHelper {

    private InternImportResolveHelper() {
    }

    public static Long resolveCompanyId(Long companyId, String companyName) {
        InternCompanyMapper mapper = SpringUtils.getBean(InternCompanyMapper.class);
        if (companyId != null) {
            InternCompany company = mapper.selectById(companyId);
            if (company == null) {
                throw new ServiceException("公司不存在或已删除");
            }
            InternPermissionHelper.checkOwner(company.getCreateBy(), "无权限使用该公司数据");
            return company.getId();
        }
        if (StringUtils.isBlank(companyName)) {
            throw new ServiceException("公司ID和公司名称不能同时为空");
        }
        LambdaQueryWrapper<InternCompany> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternCompany::getCompanyName, companyName);
        if (!InternPermissionHelper.isAdmin()) {
            lqw.eq(InternCompany::getCreateBy, InternPermissionHelper.getUserId());
        }
        List<InternCompany> list = mapper.selectList(lqw);
        if (list.isEmpty()) {
            throw new ServiceException("公司不存在或无权限访问");
        }
        if (list.size() > 1) {
            throw new ServiceException("公司名称存在多条匹配记录，请填写公司ID");
        }
        return list.get(0).getId();
    }

    public static Long resolveJobId(Long companyId, Long jobId, String jobName) {
        InternJobMapper mapper = SpringUtils.getBean(InternJobMapper.class);
        if (jobId != null) {
            InternJob job = mapper.selectById(jobId);
            if (job == null) {
                throw new ServiceException("岗位不存在或已删除");
            }
            InternPermissionHelper.checkOwner(job.getCreateBy(), "无权限使用该岗位数据");
            if (companyId != null && !companyId.equals(job.getCompanyId())) {
                throw new ServiceException("岗位不属于所选公司");
            }
            return job.getId();
        }
        if (StringUtils.isBlank(jobName)) {
            throw new ServiceException("岗位ID和岗位名称不能同时为空");
        }
        if (companyId == null) {
            throw new ServiceException("按岗位名称解析时公司不能为空");
        }
        LambdaQueryWrapper<InternJob> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternJob::getCompanyId, companyId);
        lqw.eq(InternJob::getJobName, jobName);
        if (!InternPermissionHelper.isAdmin()) {
            lqw.eq(InternJob::getCreateBy, InternPermissionHelper.getUserId());
        }
        List<InternJob> list = mapper.selectList(lqw);
        if (list.isEmpty()) {
            throw new ServiceException("岗位不存在或无权限访问");
        }
        if (list.size() > 1) {
            throw new ServiceException("岗位名称存在多条匹配记录，请填写岗位ID");
        }
        return list.get(0).getId();
    }

    public static Long resolveResumeId(Long resumeId, String resumeName) {
        InternResumeMapper mapper = SpringUtils.getBean(InternResumeMapper.class);
        if (resumeId != null) {
            InternResume resume = mapper.selectById(resumeId);
            if (resume == null) {
                throw new ServiceException("简历版本不存在或已删除");
            }
            InternPermissionHelper.checkOwner(resume.getCreateBy(), "无权限使用该简历版本");
            return resume.getId();
        }
        if (StringUtils.isBlank(resumeName)) {
            return null;
        }
        LambdaQueryWrapper<InternResume> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternResume::getResumeName, resumeName);
        if (!InternPermissionHelper.isAdmin()) {
            lqw.eq(InternResume::getCreateBy, InternPermissionHelper.getUserId());
        }
        List<InternResume> list = mapper.selectList(lqw);
        if (list.isEmpty()) {
            throw new ServiceException("简历版本不存在或无权限访问");
        }
        if (list.size() > 1) {
            throw new ServiceException("简历名称存在多条匹配记录，请填写简历ID");
        }
        return list.get(0).getId();
    }

}
