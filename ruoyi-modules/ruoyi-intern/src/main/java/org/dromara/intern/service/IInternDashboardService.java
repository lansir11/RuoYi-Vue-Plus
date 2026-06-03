package org.dromara.intern.service;

import org.dromara.intern.domain.bo.InternDashboardQueryBo;
import org.dromara.intern.domain.vo.InternDashboardVo;

/**
 * 求职数据统计Service接口
 *
 * @author Codex
 * @date 2026-06-02
 */
public interface IInternDashboardService {

    InternDashboardVo queryDashboard(InternDashboardQueryBo queryBo);

}
