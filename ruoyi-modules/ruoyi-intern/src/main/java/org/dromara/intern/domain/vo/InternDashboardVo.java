package org.dromara.intern.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 求职数据统计看板视图对象
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
public class InternDashboardVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long totalApplications;

    private Long appliedCount;

    private Long interviewCount;

    private Long offerCount;

    private Long rejectedCount;

    private BigDecimal replyRate;

    private BigDecimal interviewRate;

    private BigDecimal offerConversionRate;

    private List<InternDashboardChartItemVo> cityJobCounts;

    private List<InternDashboardChartItemVo> techStackJobCounts;

    private List<InternDashboardTrendVo> weeklyApplicationTrend;

    private List<InternDashboardChartItemVo> companyTypeApplicationDistribution;

}
