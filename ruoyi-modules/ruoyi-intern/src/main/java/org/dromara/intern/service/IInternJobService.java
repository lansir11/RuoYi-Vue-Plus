package org.dromara.intern.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.bo.InternJobBo;
import org.dromara.intern.domain.vo.InternJobVo;

import java.util.Collection;
import java.util.List;

/**
 * 实习岗位Service接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface IInternJobService {

    /**
     * 查询岗位
     */
    InternJobVo queryById(Long id);

    /**
     * 查询岗位分页列表
     */
    TableDataInfo<InternJobVo> queryPageList(InternJobBo bo, PageQuery pageQuery);

    /**
     * 查询岗位列表
     */
    List<InternJobVo> queryList(InternJobBo bo);

    /**
     * 新增岗位
     */
    Boolean insertByBo(InternJobBo bo);

    /**
     * 修改岗位
     */
    Boolean updateByBo(InternJobBo bo);

    /**
     * 校验并批量删除岗位
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
