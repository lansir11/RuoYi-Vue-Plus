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
import org.dromara.intern.domain.bo.InternApplicationBo;
import org.dromara.intern.domain.bo.InternApplicationStatusBo;
import org.dromara.intern.domain.vo.InternApplicationImportVo;
import org.dromara.intern.domain.vo.InternApplicationStatusLogVo;
import org.dromara.intern.domain.vo.InternApplicationVo;
import org.dromara.intern.listener.InternApplicationImportListener;
import org.dromara.intern.service.IInternApplicationService;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 投递记录Controller
 *
 * @author Codex
 * @date 2026-06-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/intern/application")
public class InternApplicationController extends BaseController {

    private final IInternApplicationService internApplicationService;

    /**
     * 查询投递记录列表
     */
    @SaCheckPermission("intern:application:list")
    @GetMapping("/list")
    public TableDataInfo<InternApplicationVo> list(@Validated(QueryGroup.class) InternApplicationBo bo, PageQuery pageQuery) {
        return internApplicationService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("intern:application:export")
    @Log(title = "投递记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated(QueryGroup.class) InternApplicationBo bo, HttpServletResponse response) {
        List<InternApplicationVo> list = internApplicationService.queryList(bo);
        ExcelUtil.exportExcel(list, "投递记录", InternApplicationVo.class, response);
    }

    /**
     * 导入投递记录
     */
    @SaCheckPermission("intern:application:import")
    @Log(title = "投递记录", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file) throws Exception {
        ExcelResult<InternApplicationImportVo> result = ExcelUtil.importExcel(file.getInputStream(), InternApplicationImportVo.class, new InternApplicationImportListener());
        return R.ok(result.getAnalysis());
    }

    /**
     * 获取投递记录导入模板
     */
    @SaCheckPermission("intern:application:import")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "投递导入模板", InternApplicationImportVo.class, response);
    }

    /**
     * 获取投递记录详细信息
     *
     * @param id 投递ID
     */
    @SaCheckPermission("intern:application:query")
    @GetMapping("/{id}")
    public R<InternApplicationVo> getInfo(@NotNull(message = "投递ID不能为空")
                                          @PathVariable Long id) {
        return R.ok(internApplicationService.queryById(id));
    }

    /**
     * 查询投递状态变更日志
     *
     * @param id 投递ID
     */
    @SaCheckPermission("intern:application:query")
    @GetMapping("/{id}/statusLogs")
    public R<List<InternApplicationStatusLogVo>> statusLogs(@NotNull(message = "投递ID不能为空")
                                                            @PathVariable Long id) {
        return R.ok(internApplicationService.queryStatusLogs(id));
    }

    /**
     * 新增投递记录
     */
    @SaCheckPermission("intern:application:add")
    @Log(title = "投递记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InternApplicationBo bo) {
        return toAjax(internApplicationService.insertByBo(bo));
    }

    /**
     * 修改投递记录
     */
    @SaCheckPermission("intern:application:edit")
    @Log(title = "投递记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InternApplicationBo bo) {
        return toAjax(internApplicationService.updateByBo(bo));
    }

    /**
     * 状态流转
     */
    @SaCheckPermission("intern:application:changeStatus")
    @Log(title = "投递记录状态流转", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@Validated @RequestBody InternApplicationStatusBo bo) {
        return toAjax(internApplicationService.changeStatus(bo));
    }

    /**
     * 删除投递记录
     *
     * @param ids 投递ID串
     */
    @SaCheckPermission("intern:application:remove")
    @Log(title = "投递记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "投递ID不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(internApplicationService.deleteWithValidByIds(List.of(ids), true));
    }

}
