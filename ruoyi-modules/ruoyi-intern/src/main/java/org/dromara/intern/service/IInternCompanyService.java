package org.dromara.intern.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.bo.InternCompanyBo;
import org.dromara.intern.domain.vo.InternCompanyVo;

import java.util.Collection;
import java.util.List;

/**
 * 实习投递公司Service接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface IInternCompanyService {

    /**
     * 查询实习投递公司
     *
     * @param id 公司ID
     * @return 实习投递公司
     */
    InternCompanyVo queryById(Long id);

    /**
     * 分页查询实习投递公司列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 实习投递公司分页列表
     */
    TableDataInfo<InternCompanyVo> queryPageList(InternCompanyBo bo, PageQuery pageQuery);

    /**
     * 查询实习投递公司列表
     *
     * @param bo 查询条件
     * @return 实习投递公司列表
     */
    List<InternCompanyVo> queryList(InternCompanyBo bo);

    /**
     * 新增实习投递公司
     *
     * @param bo 实习投递公司
     * @return 是否成功
     */
    Boolean insertByBo(InternCompanyBo bo);

    /**
     * 修改实习投递公司
     *
     * @param bo 实习投递公司
     * @return 是否成功
     */
    Boolean updateByBo(InternCompanyBo bo);

    /**
     * 校验并批量删除实习投递公司
     *
     * @param ids     公司ID集合
     * @param isValid 是否校验
     * @return 是否成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
