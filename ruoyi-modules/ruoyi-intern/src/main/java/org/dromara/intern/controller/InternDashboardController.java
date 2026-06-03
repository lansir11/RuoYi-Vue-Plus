package org.dromara.intern.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.intern.domain.bo.InternDashboardQueryBo;
import org.dromara.intern.domain.vo.InternDashboardVo;
import org.dromara.intern.service.IInternDashboardService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 求职数据统计看板Controller
 *
 * @author Codex
 * @date 2026-06-02
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/dashboard")
public class InternDashboardController extends BaseController {

    private final IInternDashboardService internDashboardService;

    /**
     * 查询求职统计看板
     */
    @SaCheckPermission("intern:dashboard:list")
    @GetMapping
    public R<InternDashboardVo> dashboard(InternDashboardQueryBo queryBo) {
        return R.ok(internDashboardService.queryDashboard(queryBo));
    }

}
