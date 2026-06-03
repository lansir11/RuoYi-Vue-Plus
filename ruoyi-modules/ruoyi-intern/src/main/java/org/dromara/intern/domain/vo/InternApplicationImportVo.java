package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

/**
 * 投递记录导入对象。
 *
 * @author Codex
 */
@Data
@ExcelIgnoreUnannotated
public class InternApplicationImportVo {

    @Positive(message = "公司ID必须为正数")
    @ExcelProperty(value = "公司ID")
    private Long companyId;

    @Size(max = 100, message = "公司名称长度不能超过100个字符")
    @ExcelProperty(value = "公司名称")
    private String companyName;

    @Positive(message = "岗位ID必须为正数")
    @ExcelProperty(value = "岗位ID")
    private Long jobId;

    @Size(max = 100, message = "岗位名称长度不能超过100个字符")
    @ExcelProperty(value = "岗位名称")
    private String jobName;

    @Positive(message = "简历ID必须为正数")
    @ExcelProperty(value = "简历ID")
    private Long resumeId;

    @Size(max = 100, message = "简历名称长度不能超过100个字符")
    @ExcelProperty(value = "简历名称")
    private String resumeName;

    @Size(max = 30, message = "投递渠道长度不能超过30个字符")
    @ExcelProperty(value = "投递渠道")
    private String applyChannel;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "投递时间")
    private Date applyTime;

    @Size(max = 30, message = "当前状态长度不能超过30个字符")
    @ExcelProperty(value = "当前状态")
    private String currentStatus;

    @Size(max = 10, message = "优先级长度不能超过10个字符")
    @ExcelProperty(value = "优先级")
    private String priority;

    @Size(max = 50, message = "期望薪资长度不能超过50个字符")
    @ExcelProperty(value = "期望薪资")
    private String expectedSalary;

    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    @ExcelProperty(value = "备注")
    private String remark;

}
