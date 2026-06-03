package org.dromara.intern.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.intern.domain.InternJob;
import org.dromara.intern.domain.vo.InternJobVo;

import java.util.List;

/**
 * 实习岗位Mapper接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface InternJobMapper extends BaseMapperPlus<InternJob, InternJobVo> {

    /**
     * 查询岗位分页列表
     */
    Page<InternJobVo> selectJobPage(@Param("page") Page<InternJobVo> page, @Param(Constants.WRAPPER) Wrapper<InternJob> queryWrapper);

    /**
     * 查询岗位列表
     */
    List<InternJobVo> selectJobList(@Param(Constants.WRAPPER) Wrapper<InternJob> queryWrapper);

    /**
     * 查询岗位详情
     */
    InternJobVo selectJobById(@Param("id") Long id);

}
