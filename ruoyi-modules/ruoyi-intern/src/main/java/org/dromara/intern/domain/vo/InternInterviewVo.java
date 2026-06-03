package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.intern.domain.InternInterview;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 面试记录视图对象 intern_interview
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternInterview.class)
public class InternInterviewVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "面试ID")
    private Long id;

    private Long applicationId;

    @ExcelProperty(value = "公司名称")
    private String companyName;

    @ExcelProperty(value = "岗位名称")
    private String jobName;

    @ExcelProperty(value = "面试轮次")
    private Integer roundNo;

    @ExcelProperty(value = "面试类型")
    private String interviewType;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "面试时间")
    private Date interviewTime;

    @ExcelProperty(value = "面试官")
    private String interviewer;

    @ExcelProperty(value = "面试地点或会议链接")
    private String location;

    @ExcelProperty(value = "面试问题")
    private String questionNote;

    @ExcelProperty(value = "回答复盘")
    private String reviewNote;

    @ExcelProperty(value = "面试结果")
    private String result;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "下次跟进时间")
    private Date nextFollowTime;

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
