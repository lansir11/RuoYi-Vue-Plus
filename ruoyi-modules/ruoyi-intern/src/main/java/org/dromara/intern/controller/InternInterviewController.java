package org.dromara.intern.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.core.validate.QueryGroup;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.intern.domain.bo.InternInterviewBo;
import org.dromara.intern.domain.vo.InternInterviewVo;
import org.dromara.intern.service.IInternInterviewService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 面试记录Controller
 *
 * @author Codex
 * @date 2026-06-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/interview")
public class InternInterviewController extends BaseController {

    private final IInternInterviewService internInterviewService;

    /**
     * 查询面试记录列表
     */
    @SaCheckPermission("intern:interview:list")
    @GetMapping("/list")
    public TableDataInfo<InternInterviewVo> list(@Validated(QueryGroup.class) InternInterviewBo bo, PageQuery pageQuery) {
        return internInterviewService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("intern:interview:export")
    @Log(title = "面试记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated(QueryGroup.class) InternInterviewBo bo, HttpServletResponse response) {
        List<InternInterviewVo> list = internInterviewService.queryList(bo);
        ExcelUtil.exportExcel(list, "面试记录", InternInterviewVo.class, response);
    }

    /**
     * 获取面试记录详细信息
     *
     * @param id 面试ID
     */
    @SaCheckPermission("intern:interview:query")
    @GetMapping("/{id}")
    public R<InternInterviewVo> getInfo(@NotNull(message = "面试ID不能为空")
                                        @PathVariable Long id) {
        return R.ok(internInterviewService.queryById(id));
    }

    /**
     * 按投递记录查询面试历史
     *
     * @param applicationId 投递ID
     */
    @SaCheckPermission("intern:interview:query")
    @GetMapping("/application/{applicationId}")
    public R<List<InternInterviewVo>> listByApplication(@NotNull(message = "投递ID不能为空")
                                                        @PathVariable Long applicationId) {
        return R.ok(internInterviewService.queryByApplicationId(applicationId));
    }

    /**
     * 新增面试记录
     */
    @SaCheckPermission("intern:interview:add")
    @Log(title = "面试记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InternInterviewBo bo) {
        return toAjax(internInterviewService.insertByBo(bo));
    }

    /**
     * 修改面试记录
     */
    @SaCheckPermission("intern:interview:edit")
    @Log(title = "面试记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InternInterviewBo bo) {
        return toAjax(internInterviewService.updateByBo(bo));
    }

    /**
     * 删除面试记录
     *
     * @param ids 面试ID串
     */
    @SaCheckPermission("intern:interview:remove")
    @Log(title = "面试记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "面试ID不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(internInterviewService.deleteWithValidByIds(List.of(ids), true));
    }

}
