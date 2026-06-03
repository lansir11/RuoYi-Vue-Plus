package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 公司导入对象。
 *
 * @author Codex
 */
@Data
@ExcelIgnoreUnannotated
public class InternCompanyImportVo {

    @NotBlank(message = "公司名称不能为空")
    @Size(max = 100, message = "公司名称长度不能超过100个字符")
    @ExcelProperty(value = "公司名称")
    private String companyName;

    @Size(max = 60, message = "公司简称长度不能超过60个字符")
    @ExcelProperty(value = "公司简称")
    private String shortName;

    @Size(max = 30, message = "公司类型长度不能超过30个字符")
    @ExcelProperty(value = "公司类型")
    private String companyType;

    @Size(max = 50, message = "所属行业长度不能超过50个字符")
    @ExcelProperty(value = "所属行业")
    private String industry;

    @Size(max = 255, message = "官网地址长度不能超过255个字符")
    @ExcelProperty(value = "官网地址")
    private String website;

    @Size(max = 50, message = "所在城市长度不能超过50个字符")
    @ExcelProperty(value = "所在城市")
    private String city;

    @Size(max = 30, message = "公司规模长度不能超过30个字符")
    @ExcelProperty(value = "公司规模")
    private String companySize;

    @Size(max = 30, message = "融资阶段长度不能超过30个字符")
    @ExcelProperty(value = "融资阶段")
    private String financingStage;

    @Size(max = 10, message = "状态长度不能超过10个字符")
    @ExcelProperty(value = "状态")
    private String status;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @ExcelProperty(value = "备注")
    private String remark;

}
