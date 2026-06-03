package org.dromara.intern.listener;

import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.intern.domain.bo.InternCompanyBo;
import org.dromara.intern.domain.vo.InternCompanyImportVo;
import org.dromara.intern.service.IInternCompanyService;

/**
 * 公司导入监听器。
 *
 * @author Codex
 */
public class InternCompanyImportListener extends AbstractInternImportListener<InternCompanyImportVo> {

    private final IInternCompanyService companyService = SpringUtils.getBean(IInternCompanyService.class);

    @Override
    protected void importRow(InternCompanyImportVo data) {
        InternCompanyBo bo = new InternCompanyBo();
        bo.setCompanyName(data.getCompanyName());
        bo.setShortName(data.getShortName());
        bo.setCompanyType(data.getCompanyType());
        bo.setIndustry(data.getIndustry());
        bo.setWebsite(data.getWebsite());
        bo.setCity(data.getCity());
        bo.setCompanySize(data.getCompanySize());
        bo.setFinancingStage(data.getFinancingStage());
        bo.setStatus(data.getStatus());
        bo.setRemark(data.getRemark());
        ValidatorUtils.validate(bo, AddGroup.class);
        companyService.insertByBo(bo);
    }

    @Override
    protected String rowName(InternCompanyImportVo data) {
        return data.getCompanyName();
    }

}
