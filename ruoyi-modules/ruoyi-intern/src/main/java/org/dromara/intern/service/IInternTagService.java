package org.dromara.intern.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.bo.InternBizTagBindBo;
import org.dromara.intern.domain.bo.InternTagBo;
import org.dromara.intern.domain.vo.InternTagVo;

import java.util.Collection;
import java.util.List;

/**
 * 标签Service接口
 *
 * @author Codex
 * @date 2026-06-02
 */
public interface IInternTagService {

    InternTagVo queryById(Long id);

    TableDataInfo<InternTagVo> queryPageList(InternTagBo bo, PageQuery pageQuery);

    List<InternTagVo> queryList(InternTagBo bo);

    List<InternTagVo> queryByBiz(String bizType, Long bizId);

    Boolean bindBizTags(InternBizTagBindBo bo);

    Boolean insertByBo(InternTagBo bo);

    Boolean updateByBo(InternTagBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
