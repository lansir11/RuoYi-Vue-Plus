package org.dromara.intern.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.intern.domain.InternApplication;
import org.dromara.intern.domain.vo.InternApplicationVo;

import java.util.List;

/**
 * 投递记录Mapper接口
 *
 * @author Codex
 * @date 2026-06-01
 */
public interface InternApplicationMapper extends BaseMapperPlus<InternApplication, InternApplicationVo> {

    Page<InternApplicationVo> selectApplicationPage(@Param("page") Page<InternApplicationVo> page, @Param(Constants.WRAPPER) Wrapper<InternApplication> queryWrapper);

    List<InternApplicationVo> selectApplicationList(@Param(Constants.WRAPPER) Wrapper<InternApplication> queryWrapper);

    InternApplicationVo selectApplicationById(@Param("id") Long id);

}
