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
import org.dromara.intern.domain.bo.InternAttachmentBo;
import org.dromara.intern.domain.vo.InternAttachmentVo;
import org.dromara.intern.service.IInternAttachmentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * 附件Controller
 *
 * @author Codex
 * @date 2026-06-02
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/attachment")
public class InternAttachmentController extends BaseController {

    private final IInternAttachmentService internAttachmentService;

    /**
     * 查询附件列表
     */
    @SaCheckPermission("intern:attachment:list")
    @GetMapping("/list")
    public TableDataInfo<InternAttachmentVo> list(@Validated(QueryGroup.class) InternAttachmentBo bo, PageQuery pageQuery) {
        return internAttachmentService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("intern:attachment:export")
    @Log(title = "附件管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated(QueryGroup.class) InternAttachmentBo bo, HttpServletResponse response) {
        List<InternAttachmentVo> list = internAttachmentService.queryList(bo);
        ExcelUtil.exportExcel(list, "附件管理", InternAttachmentVo.class, response);
    }

    /**
     * 获取附件详细信息
     */
    @SaCheckPermission("intern:attachment:query")
    @GetMapping("/{id}")
    public R<InternAttachmentVo> getInfo(@NotNull(message = "附件ID不能为空") @PathVariable Long id) {
        return R.ok(internAttachmentService.queryById(id));
    }

    /**
     * 新增附件
     */
    @SaCheckPermission("intern:attachment:add")
    @Log(title = "附件管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InternAttachmentBo bo) {
        return toAjax(internAttachmentService.insertByBo(bo));
    }

    /**
     * 修改附件
     */
    @SaCheckPermission("intern:attachment:edit")
    @Log(title = "附件管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InternAttachmentBo bo) {
        return toAjax(internAttachmentService.updateByBo(bo));
    }

    /**
     * 下载附件
     */
    @SaCheckPermission("intern:attachment:download")
    @GetMapping("/download/{id}")
    public void download(@NotNull(message = "附件ID不能为空") @PathVariable Long id, HttpServletResponse response) throws IOException {
        internAttachmentService.download(id, response);
    }

    /**
     * 删除附件
     */
    @SaCheckPermission("intern:attachment:remove")
    @Log(title = "附件管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "附件ID不能为空") @PathVariable Long[] ids) {
        return toAjax(internAttachmentService.deleteWithValidByIds(List.of(ids), true));
    }

}
