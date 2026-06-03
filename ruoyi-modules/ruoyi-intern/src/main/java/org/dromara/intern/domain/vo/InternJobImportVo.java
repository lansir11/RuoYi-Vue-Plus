package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 岗位导入对象。
 *
 * @author Codex
 */
@Data
@ExcelIgnoreUnannotated
public class InternJobImportVo {

    @Positive(message = "公司ID必须为正数")
    @ExcelProperty(value = "公司ID")
    private Long companyId;

    @Size(max = 100, message = "公司名称长度不能超过100个字符")
    @ExcelProperty(value = "公司名称")
    private String companyName;

    @NotBlank(message = "岗位名称不能为空")
    @Size(max = 100, message = "岗位名称长度不能超过100个字符")
    @ExcelProperty(value = "岗位名称")
    private String jobName;

    @Size(max = 50, message = "岗位类型长度不能超过50个字符")
    @ExcelProperty(value = "岗位类型")
    private String jobType;

    @Size(max = 50, message = "工作城市长度不能超过50个字符")
    @ExcelProperty(value = "工作城市")
    private String city;

    @DecimalMin(value = "0", message = "薪资下限不能小于0")
    @ExcelProperty(value = "薪资下限")
    private BigDecimal salaryMin;

    @DecimalMin(value = "0", message = "薪资上限不能小于0")
    @ExcelProperty(value = "薪资上限")
    private BigDecimal salaryMax;

    @Size(max = 30, message = "学历要求长度不能超过30个字符")
    @ExcelProperty(value = "学历要求")
    private String educationRequired;

    @Size(max = 50, message = "经验要求长度不能超过50个字符")
    @ExcelProperty(value = "经验要求")
    private String experienceRequired;

    @Size(max = 500, message = "技术栈长度不能超过500个字符")
    @ExcelProperty(value = "技术栈")
    private String techStack;

    @Size(max = 500, message = "JD链接长度不能超过500个字符")
    @ExcelProperty(value = "JD链接")
    private String jdUrl;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "投递截止时间")
    private Date deadlineTime;

    @Size(max = 30, message = "岗位状态长度不能超过30个字符")
    @ExcelProperty(value = "岗位状态")
    private String jobStatus;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @ExcelProperty(value = "备注")
    private String remark;

}
