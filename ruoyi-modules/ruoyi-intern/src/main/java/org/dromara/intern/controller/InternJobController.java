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
import org.dromara.common.excel.core.ExcelResult;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.intern.domain.bo.InternJobBo;
import org.dromara.intern.domain.vo.InternJobImportVo;
import org.dromara.intern.domain.vo.InternJobVo;
import org.dromara.intern.listener.InternJobImportListener;
import org.dromara.intern.service.IInternJobService;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 实习岗位Controller
 *
 * @author Codex
 * @date 2026-06-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/job")
public class InternJobController extends BaseController {

    private final IInternJobService internJobService;

    /**
     * 查询岗位列表
     */
    @SaCheckPermission("intern:job:list")
    @GetMapping("/list")
    public TableDataInfo<InternJobVo> list(@Validated(QueryGroup.class) InternJobBo bo, PageQuery pageQuery) {
        return internJobService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出岗位列表
     */
    @SaCheckPermission("intern:job:export")
    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated(QueryGroup.class) InternJobBo bo, HttpServletResponse response) {
        List<InternJobVo> list = internJobService.queryList(bo);
        ExcelUtil.exportExcel(list, "岗位管理", InternJobVo.class, response);
    }

    /**
     * 导入岗位数据
     */
    @SaCheckPermission("intern:job:import")
    @Log(title = "岗位管理", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file) throws Exception {
        ExcelResult<InternJobImportVo> result = ExcelUtil.importExcel(file.getInputStream(), InternJobImportVo.class, new InternJobImportListener());
        return R.ok(result.getAnalysis());
    }

    /**
     * 获取岗位导入模板
     */
    @SaCheckPermission("intern:job:import")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "岗位导入模板", InternJobImportVo.class, response);
    }

    /**
     * 获取岗位详细信息
     *
     * @param id 岗位ID
     */
    @SaCheckPermission("intern:job:query")
    @GetMapping("/{id}")
    public R<InternJobVo> getInfo(@NotNull(message = "岗位ID不能为空")
                                  @PathVariable Long id) {
        return R.ok(internJobService.queryById(id));
    }

    /**
     * 新增岗位
     */
    @SaCheckPermission("intern:job:add")
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InternJobBo bo) {
        return toAjax(internJobService.insertByBo(bo));
    }

    /**
     * 修改岗位
     */
    @SaCheckPermission("intern:job:edit")
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InternJobBo bo) {
        return toAjax(internJobService.updateByBo(bo));
    }

    /**
     * 删除岗位
     *
     * @param ids 岗位ID串
     */
    @SaCheckPermission("intern:job:remove")
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "岗位ID不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(internJobService.deleteWithValidByIds(List.of(ids), true));
    }

}
