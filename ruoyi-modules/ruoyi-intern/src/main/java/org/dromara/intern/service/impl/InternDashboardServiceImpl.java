package org.dromara.intern.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.intern.domain.bo.InternDashboardQueryBo;
import org.dromara.intern.domain.vo.InternDashboardChartItemVo;
import org.dromara.intern.domain.vo.InternDashboardVo;
import org.dromara.intern.mapper.InternDashboardMapper;
import org.dromara.intern.service.IInternDashboardService;
import org.dromara.intern.support.InternPermissionHelper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 求职数据统计Service业务层处理
 *
 * @author Codex
 * @date 2026-06-02
 */
@RequiredArgsConstructor
@Service
public class InternDashboardServiceImpl implements IInternDashboardService {

    private static final Pattern TECH_SPLIT_PATTERN = Pattern.compile("[,，/、;；\\s]+");

    private final InternDashboardMapper dashboardMapper;

    @Override
    public InternDashboardVo queryDashboard(InternDashboardQueryBo queryBo) {
        if (!InternPermissionHelper.isAdmin()) {
            queryBo.setOwnerUserId(InternPermissionHelper.getUserId());
        } else {
            queryBo.setOwnerUserId(null);
        }
        InternDashboardVo vo = new InternDashboardVo();
        Long totalApplications = defaultLong(dashboardMapper.selectApplicationCount(queryBo));
        Map<String, Long> statusCounts = buildStatusCounts(queryBo);
        Long appliedCount = statusCounts.getOrDefault(InternApplicationServiceImpl.STATUS_APPLIED, 0L);
        Long writtenCount = statusCounts.getOrDefault(InternApplicationServiceImpl.STATUS_WRITTEN, 0L);
        Long interviewStatusCount = statusCounts.getOrDefault(InternApplicationServiceImpl.STATUS_INTERVIEW, 0L);
        Long offerCount = statusCounts.getOrDefault(InternApplicationServiceImpl.STATUS_OFFER, 0L);
        Long rejectedCount = statusCounts.getOrDefault(InternApplicationServiceImpl.STATUS_REJECTED, 0L);
        Long interviewCount = interviewStatusCount + offerCount;
        Long replyCount = writtenCount + interviewStatusCount + offerCount + rejectedCount;

        vo.setTotalApplications(totalApplications);
        vo.setAppliedCount(appliedCount);
        vo.setInterviewCount(interviewCount);
        vo.setOfferCount(offerCount);
        vo.setRejectedCount(rejectedCount);
        vo.setReplyRate(calcRate(replyCount, totalApplications));
        vo.setInterviewRate(calcRate(interviewCount, totalApplications));
        vo.setOfferConversionRate(calcRate(offerCount, interviewCount));
        vo.setCityJobCounts(dashboardMapper.selectCityJobCounts(queryBo));
        vo.setTechStackJobCounts(buildTechStackCounts(queryBo));
        vo.setWeeklyApplicationTrend(dashboardMapper.selectWeeklyApplicationTrend(queryBo));
        vo.setCompanyTypeApplicationDistribution(dashboardMapper.selectCompanyTypeApplicationDistribution(queryBo));
        return vo;
    }

    private Map<String, Long> buildStatusCounts(InternDashboardQueryBo queryBo) {
        Map<String, Long> result = new HashMap<>();
        List<Map<String, Object>> rows = dashboardMapper.selectApplicationStatusCounts(queryBo);
        for (Map<String, Object> row : rows) {
            Object status = row.get("status");
            Object count = row.get("count");
            if (status != null && count != null) {
                result.put(status.toString(), ((Number) count).longValue());
            }
        }
        return result;
    }

    private List<InternDashboardChartItemVo> buildTechStackCounts(InternDashboardQueryBo queryBo) {
        Map<String, Long> counter = new HashMap<>();
        for (String techStack : dashboardMapper.selectTechStackList(queryBo)) {
            if (StringUtils.isBlank(techStack)) {
                continue;
            }
            String[] tokens = TECH_SPLIT_PATTERN.split(techStack);
            for (String token : tokens) {
                String normalized = normalizeTech(token);
                if (StringUtils.isBlank(normalized)) {
                    continue;
                }
                counter.merge(normalized, 1L, Long::sum);
            }
        }
        return counter.entrySet().stream()
            .map(entry -> new InternDashboardChartItemVo(entry.getKey(), entry.getValue()))
            .sorted(Comparator.comparing(InternDashboardChartItemVo::getValue).reversed()
                .thenComparing(InternDashboardChartItemVo::getName))
            .limit(12)
            .collect(Collectors.toList());
    }

    private String normalizeTech(String value) {
        if (StringUtils.isBlank(value)) {
            return "";
        }
        String trimmed = value.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        return switch (lower) {
            case "springboot" -> "Spring Boot";
            case "springcloud" -> "Spring Cloud";
            case "mysql" -> "MySQL";
            case "redis" -> "Redis";
            case "java" -> "Java";
            case "vue", "vue.js" -> "Vue";
            case "js", "javascript" -> "JavaScript";
            case "ts", "typescript" -> "TypeScript";
            default -> trimmed;
        };
    }

    private BigDecimal calcRate(Long numerator, Long denominator) {
        if (denominator == null || denominator == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(defaultLong(numerator))
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

}
