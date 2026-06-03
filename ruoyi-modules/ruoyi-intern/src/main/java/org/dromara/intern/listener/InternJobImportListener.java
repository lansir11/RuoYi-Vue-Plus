package org.dromara.intern.listener;

import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.intern.domain.bo.InternJobBo;
import org.dromara.intern.domain.vo.InternJobImportVo;
import org.dromara.intern.service.IInternJobService;
import org.dromara.intern.support.InternImportResolveHelper;

/**
 * 岗位导入监听器。
 *
 * @author Codex
 */
public class InternJobImportListener extends AbstractInternImportListener<InternJobImportVo> {

    private final IInternJobService jobService = SpringUtils.getBean(IInternJobService.class);

    @Override
    protected void importRow(InternJobImportVo data) {
        InternJobBo bo = new InternJobBo();
        bo.setCompanyId(InternImportResolveHelper.resolveCompanyId(data.getCompanyId(), data.getCompanyName()));
        bo.setJobName(data.getJobName());
        bo.setJobType(data.getJobType());
        bo.setCity(data.getCity());
        bo.setSalaryMin(data.getSalaryMin());
        bo.setSalaryMax(data.getSalaryMax());
        bo.setEducationRequired(data.getEducationRequired());
        bo.setExperienceRequired(data.getExperienceRequired());
        bo.setTechStack(data.getTechStack());
        bo.setJdUrl(data.getJdUrl());
        bo.setDeadlineTime(data.getDeadlineTime());
        bo.setJobStatus(data.getJobStatus());
        bo.setRemark(data.getRemark());
        ValidatorUtils.validate(bo, AddGroup.class);
        jobService.insertByBo(bo);
    }

    @Override
    protected String rowName(InternJobImportVo data) {
        return data.getJobName();
    }

}
