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
import org.dromara.intern.domain.bo.InternCompanyBo;
import org.dromara.intern.domain.vo.InternCompanyImportVo;
import org.dromara.intern.domain.vo.InternCompanyVo;
import org.dromara.intern.listener.InternCompanyImportListener;
import org.dromara.intern.service.IInternCompanyService;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 实习投递公司Controller
 *
 * @author Codex
 * @date 2026-06-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/company")
public class InternCompanyController extends BaseController {

    private final IInternCompanyService internCompanyService;

    /**
     * 查询公司列表
     */
    @SaCheckPermission("intern:company:list")
    @GetMapping("/list")
    public TableDataInfo<InternCompanyVo> list(@Validated(QueryGroup.class) InternCompanyBo bo, PageQuery pageQuery) {
        return internCompanyService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出公司列表
     */
    @SaCheckPermission("intern:company:export")
    @Log(title = "公司管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated(QueryGroup.class) InternCompanyBo bo, HttpServletResponse response) {
        List<InternCompanyVo> list = internCompanyService.queryList(bo);
        ExcelUtil.exportExcel(list, "公司管理", InternCompanyVo.class, response);
    }

    /**
     * 导入公司数据
     */
    @SaCheckPermission("intern:company:import")
    @Log(title = "公司管理", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file) throws Exception {
        ExcelResult<InternCompanyImportVo> result = ExcelUtil.importExcel(file.getInputStream(), InternCompanyImportVo.class, new InternCompanyImportListener());
        return R.ok(result.getAnalysis());
    }

    /**
     * 获取公司导入模板
     */
    @SaCheckPermission("intern:company:import")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "公司导入模板", InternCompanyImportVo.class, response);
    }

    /**
     * 获取公司详细信息
     *
     * @param id 公司ID
     */
    @SaCheckPermission("intern:company:query")
    @GetMapping("/{id}")
    public R<InternCompanyVo> getInfo(@NotNull(message = "公司ID不能为空")
                                      @PathVariable Long id) {
        return R.ok(internCompanyService.queryById(id));
    }

    /**
     * 新增公司
     */
    @SaCheckPermission("intern:company:add")
    @Log(title = "公司管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InternCompanyBo bo) {
        return toAjax(internCompanyService.insertByBo(bo));
    }

    /**
     * 修改公司
     */
    @SaCheckPermission("intern:company:edit")
    @Log(title = "公司管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InternCompanyBo bo) {
        return toAjax(internCompanyService.updateByBo(bo));
    }

    /**
     * 删除公司
     *
     * @param ids 公司ID串
     */
    @SaCheckPermission("intern:company:remove")
    @Log(title = "公司管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "公司ID不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(internCompanyService.deleteWithValidByIds(List.of(ids), true));
    }

}
