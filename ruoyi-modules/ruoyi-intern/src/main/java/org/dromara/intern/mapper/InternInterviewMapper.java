package org.dromara.intern.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.intern.domain.InternInterview;
import org.dromara.intern.domain.vo.InternInterviewVo;

import java.util.List;

/**
 * 面试记录Mapper接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface InternInterviewMapper extends BaseMapperPlus<InternInterview, InternInterviewVo> {

    /**
     * 查询面试记录分页列表
     */
    Page<InternInterviewVo> selectInterviewPage(@Param("page") Page<InternInterviewVo> page, @Param(Constants.WRAPPER) Wrapper<InternInterview> queryWrapper);

    /**
     * 查询面试记录列表
     */
    List<InternInterviewVo> selectInterviewList(@Param(Constants.WRAPPER) Wrapper<InternInterview> queryWrapper);

    /**
     * 查询面试记录详情
     */
    InternInterviewVo selectInterviewById(@Param("id") Long id);

}
