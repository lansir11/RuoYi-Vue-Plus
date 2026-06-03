package org.dromara.intern.mapper;

import org.apache.ibatis.annotations.Param;
import org.dromara.intern.domain.bo.InternDashboardQueryBo;
import org.dromara.intern.domain.vo.InternDashboardChartItemVo;
import org.dromara.intern.domain.vo.InternDashboardTrendVo;

import java.util.List;
import java.util.Map;

/**
 * 求职数据统计Mapper接口
 *
 * @author Codex
 * @date 2026-06-02
 */
public interface InternDashboardMapper {

    Long selectApplicationCount(@Param("query") InternDashboardQueryBo query);

    List<Map<String, Object>> selectApplicationStatusCounts(@Param("query") InternDashboardQueryBo query);

    List<InternDashboardChartItemVo> selectCityJobCounts(@Param("query") InternDashboardQueryBo query);

    List<String> selectTechStackList(@Param("query") InternDashboardQueryBo query);

    List<InternDashboardTrendVo> selectWeeklyApplicationTrend(@Param("query") InternDashboardQueryBo query);

    List<InternDashboardChartItemVo> selectCompanyTypeApplicationDistribution(@Param("query") InternDashboardQueryBo query);

}
