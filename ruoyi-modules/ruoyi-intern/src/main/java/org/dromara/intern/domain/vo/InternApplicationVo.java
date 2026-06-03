package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.intern.domain.InternApplication;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 投递记录视图对象 intern_application
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternApplication.class)
public class InternApplicationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "投递ID")
    private Long id;

    private Long companyId;

    @ExcelProperty(value = "公司名称")
    private String companyName;

    private Long jobId;

    @ExcelProperty(value = "岗位名称")
    private String jobName;

    private Long resumeId;

    @ExcelProperty(value = "简历名称")
    private String resumeName;

    @ExcelProperty(value = "投递渠道")
    private String applyChannel;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "投递时间")
    private Date applyTime;

    @ExcelProperty(value = "当前状态")
    private String currentStatus;

    @ExcelProperty(value = "优先级")
    private String priority;

    @ExcelProperty(value = "期望薪资")
    private String expectedSalary;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    private Long createBy;

    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "createBy")
    private String createByName;

    private Date updateTime;

    private Long updateBy;

    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "updateBy")
    private String updateByName;

}
