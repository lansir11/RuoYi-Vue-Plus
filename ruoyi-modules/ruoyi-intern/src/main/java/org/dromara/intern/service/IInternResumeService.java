package org.dromara.intern.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.bo.InternResumeBo;
import org.dromara.intern.domain.vo.InternResumeVo;

import java.util.Collection;
import java.util.List;

/**
 * 简历版本Service接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface IInternResumeService {

    /**
     * 查询简历版本
     */
    InternResumeVo queryById(Long id);

    /**
     * 查询简历版本分页列表
     */
    TableDataInfo<InternResumeVo> queryPageList(InternResumeBo bo, PageQuery pageQuery);

    /**
     * 查询简历版本列表
     */
    List<InternResumeVo> queryList(InternResumeBo bo);

    /**
     * 新增简历版本
     */
    Boolean insertByBo(InternResumeBo bo);

    /**
     * 修改简历版本
     */
    Boolean updateByBo(InternResumeBo bo);

    /**
     * 设置默认简历
     */
    Boolean setDefault(Long id);

    /**
     * 校验并批量删除简历版本
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
