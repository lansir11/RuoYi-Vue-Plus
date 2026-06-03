package org.dromara.intern.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.bo.InternApplicationBo;
import org.dromara.intern.domain.bo.InternApplicationStatusBo;
import org.dromara.intern.domain.vo.InternApplicationStatusLogVo;
import org.dromara.intern.domain.vo.InternApplicationVo;

import java.util.Collection;
import java.util.List;

/**
 * 投递记录Service接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface IInternApplicationService {

    InternApplicationVo queryById(Long id);

    TableDataInfo<InternApplicationVo> queryPageList(InternApplicationBo bo, PageQuery pageQuery);

    List<InternApplicationVo> queryList(InternApplicationBo bo);

    List<InternApplicationStatusLogVo> queryStatusLogs(Long applicationId);

    Boolean insertByBo(InternApplicationBo bo);

    Boolean updateByBo(InternApplicationBo bo);

    Boolean changeStatus(InternApplicationStatusBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
