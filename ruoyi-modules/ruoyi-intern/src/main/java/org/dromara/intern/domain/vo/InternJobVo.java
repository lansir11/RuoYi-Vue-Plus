package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.intern.domain.InternJob;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 实习岗位视图对象 intern_job
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternJob.class)
public class InternJobVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 岗位ID
     */
    @ExcelProperty(value = "岗位ID")
    private Long id;

    /**
     * 岗位名称
     */
    @ExcelProperty(value = "岗位名称")
    private String jobName;

    /**
     * 公司ID
     */
    private Long companyId;

    /**
     * 公司名称
     */
    @ExcelProperty(value = "公司名称")
    private String companyName;

    /**
     * 岗位类型
     */
    @ExcelProperty(value = "岗位类型")
    private String jobType;

    /**
     * 工作城市
     */
    @ExcelProperty(value = "工作城市")
    private String city;

    /**
     * 薪资下限
     */
    @ExcelProperty(value = "薪资下限")
    private BigDecimal salaryMin;

    /**
     * 薪资上限
     */
    @ExcelProperty(value = "薪资上限")
    private BigDecimal salaryMax;

    /**
     * 学历要求
     */
    @ExcelProperty(value = "学历要求")
    private String educationRequired;

    /**
     * 经验要求
     */
    @ExcelProperty(value = "经验要求")
    private String experienceRequired;

    /**
     * 技术栈
     */
    @ExcelProperty(value = "技术栈")
    private String techStack;

    /**
     * JD链接
     */
    @ExcelProperty(value = "JD链接")
    private String jdUrl;

    /**
     * 投递截止时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "投递截止时间")
    private Date deadlineTime;

    /**
     * 岗位状态
     */
    @ExcelProperty(value = "岗位状态")
    private String jobStatus;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建人账号
     */
    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "createBy")
    private String createByName;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 更新人
     */
    private Long updateBy;

    /**
     * 更新人账号
     */
    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "updateBy")
    private String updateByName;

    /**
     * 标签列表
     */
    private List<InternTagVo> tags;

}
