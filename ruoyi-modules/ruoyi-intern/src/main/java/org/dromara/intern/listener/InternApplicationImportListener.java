package org.dromara.intern.listener;

import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.intern.domain.bo.InternApplicationBo;
import org.dromara.intern.domain.vo.InternApplicationImportVo;
import org.dromara.intern.service.IInternApplicationService;
import org.dromara.intern.support.InternImportResolveHelper;

/**
 * 投递记录导入监听器。
 *
 * @author Codex
 */
public class InternApplicationImportListener extends AbstractInternImportListener<InternApplicationImportVo> {

    private static final String STATUS_PENDING = "pending";
    private static final String PRIORITY_MEDIUM = "medium";

    private final IInternApplicationService applicationService = SpringUtils.getBean(IInternApplicationService.class);

    @Override
    protected void importRow(InternApplicationImportVo data) {
        Long companyId = InternImportResolveHelper.resolveCompanyId(data.getCompanyId(), data.getCompanyName());
        Long jobId = InternImportResolveHelper.resolveJobId(companyId, data.getJobId(), data.getJobName());
        Long resumeId = InternImportResolveHelper.resolveResumeId(data.getResumeId(), data.getResumeName());

        InternApplicationBo bo = new InternApplicationBo();
        bo.setCompanyId(companyId);
        bo.setJobId(jobId);
        bo.setResumeId(resumeId);
        bo.setApplyChannel(data.getApplyChannel());
        bo.setApplyTime(data.getApplyTime());
        bo.setCurrentStatus(StringUtils.blankToDefault(data.getCurrentStatus(), STATUS_PENDING));
        bo.setPriority(StringUtils.blankToDefault(data.getPriority(), PRIORITY_MEDIUM));
        bo.setExpectedSalary(data.getExpectedSalary());
        bo.setRemark(data.getRemark());
        ValidatorUtils.validate(bo, AddGroup.class);
        applicationService.insertByBo(bo);
    }

    @Override
    protected String rowName(InternApplicationImportVo data) {
        if (StringUtils.isNotBlank(data.getJobName())) {
            return data.getJobName();
        }
        return data.getJobId() == null ? "投递记录" : String.valueOf(data.getJobId());
    }

}
