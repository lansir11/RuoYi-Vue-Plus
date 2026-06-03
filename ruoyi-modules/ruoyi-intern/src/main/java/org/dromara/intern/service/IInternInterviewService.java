package org.dromara.intern.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.bo.InternInterviewBo;
import org.dromara.intern.domain.vo.InternInterviewVo;

import java.util.Collection;
import java.util.List;

/**
 * 面试记录Service接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface IInternInterviewService {

    InternInterviewVo queryById(Long id);

    TableDataInfo<InternInterviewVo> queryPageList(InternInterviewBo bo, PageQuery pageQuery);

    List<InternInterviewVo> queryList(InternInterviewBo bo);

    List<InternInterviewVo> queryByApplicationId(Long applicationId);

    Boolean insertByBo(InternInterviewBo bo);

    Boolean updateByBo(InternInterviewBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
