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
import org.dromara.intern.domain.bo.InternResumeBo;
import org.dromara.intern.domain.vo.InternResumeVo;
import org.dromara.intern.service.IInternResumeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 简历版本Controller
 *
 * @author Codex
 * @date 2026-06-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/resume")
public class InternResumeController extends BaseController {

    private final IInternResumeService internResumeService;

    /**
     * 查询简历版本列表
     */
    @SaCheckPermission("intern:resume:list")
    @GetMapping("/list")
    public TableDataInfo<InternResumeVo> list(@Validated(QueryGroup.class) InternResumeBo bo, PageQuery pageQuery) {
        return internResumeService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("intern:resume:export")
    @Log(title = "简历版本", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated(QueryGroup.class) InternResumeBo bo, HttpServletResponse response) {
        List<InternResumeVo> list = internResumeService.queryList(bo);
        ExcelUtil.exportExcel(list, "简历版本", InternResumeVo.class, response);
    }

    /**
     * 获取简历版本详细信息
     *
     * @param id 简历ID
     */
    @SaCheckPermission("intern:resume:query")
    @GetMapping("/{id}")
    public R<InternResumeVo> getInfo(@NotNull(message = "简历ID不能为空")
                                     @PathVariable Long id) {
        return R.ok(internResumeService.queryById(id));
    }

    /**
     * 新增简历版本
     */
    @SaCheckPermission("intern:resume:add")
    @Log(title = "简历版本", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InternResumeBo bo) {
        return toAjax(internResumeService.insertByBo(bo));
    }

    /**
     * 修改简历版本
     */
    @SaCheckPermission("intern:resume:edit")
    @Log(title = "简历版本", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InternResumeBo bo) {
        return toAjax(internResumeService.updateByBo(bo));
    }

    /**
     * 设置默认简历
     *
     * @param id 简历ID
     */
    @SaCheckPermission("intern:resume:setDefault")
    @Log(title = "简历版本", businessType = BusinessType.UPDATE)
    @PutMapping("/setDefault/{id}")
    public R<Void> setDefault(@NotNull(message = "简历ID不能为空")
                              @PathVariable Long id) {
        return toAjax(internResumeService.setDefault(id));
    }

    /**
     * 删除简历版本
     *
     * @param ids 简历ID串
     */
    @SaCheckPermission("intern:resume:remove")
    @Log(title = "简历版本", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "简历ID不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(internResumeService.deleteWithValidByIds(List.of(ids), true));
    }

}
