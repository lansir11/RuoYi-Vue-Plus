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
import org.dromara.intern.domain.bo.InternBizTagBindBo;
import org.dromara.intern.domain.bo.InternTagBo;
import org.dromara.intern.domain.vo.InternTagVo;
import org.dromara.intern.service.IInternTagService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签Controller
 *
 * @author Codex
 * @date 2026-06-02
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/tag")
public class InternTagController extends BaseController {

    private final IInternTagService internTagService;

    /**
     * 查询标签列表
     */
    @SaCheckPermission("intern:tag:list")
    @GetMapping("/list")
    public TableDataInfo<InternTagVo> list(@Validated(QueryGroup.class) InternTagBo bo, PageQuery pageQuery) {
        return internTagService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("intern:tag:export")
    @Log(title = "标签管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated(QueryGroup.class) InternTagBo bo, HttpServletResponse response) {
        List<InternTagVo> list = internTagService.queryList(bo);
        ExcelUtil.exportExcel(list, "标签管理", InternTagVo.class, response);
    }

    /**
     * 获取标签详细信息
     */
    @SaCheckPermission("intern:tag:query")
    @GetMapping("/{id}")
    public R<InternTagVo> getInfo(@NotNull(message = "标签ID不能为空") @PathVariable Long id) {
        return R.ok(internTagService.queryById(id));
    }

    /**
     * 查询业务对象已绑定标签
     */
    @SaCheckPermission("intern:tag:query")
    @GetMapping("/biz/{bizType}/{bizId}")
    public R<List<InternTagVo>> listByBiz(@PathVariable String bizType,
                                          @NotNull(message = "业务ID不能为空") @PathVariable Long bizId) {
        return R.ok(internTagService.queryByBiz(bizType, bizId));
    }

    /**
     * 绑定业务标签
     */
    @SaCheckPermission("intern:tag:bind")
    @Log(title = "标签绑定", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/bind")
    public R<Void> bind(@Validated @RequestBody InternBizTagBindBo bo) {
        return toAjax(internTagService.bindBizTags(bo));
    }

    /**
     * 新增标签
     */
    @SaCheckPermission("intern:tag:add")
    @Log(title = "标签管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InternTagBo bo) {
        return toAjax(internTagService.insertByBo(bo));
    }

    /**
     * 修改标签
     */
    @SaCheckPermission("intern:tag:edit")
    @Log(title = "标签管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InternTagBo bo) {
        return toAjax(internTagService.updateByBo(bo));
    }

    /**
     * 删除标签
     */
    @SaCheckPermission("intern:tag:remove")
    @Log(title = "标签管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "标签ID不能为空") @PathVariable Long[] ids) {
        return toAjax(internTagService.deleteWithValidByIds(List.of(ids), true));
    }

}
