package org.dromara.intern.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.intern.domain.InternJob;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 实习岗位业务对象 intern_job
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InternJob.class, reverseConvertGenerate = false)
public class InternJobBo extends BaseEntity {

    /**
     * 岗位ID
     */
    @NotNull(message = "岗位ID不能为空", groups = {EditGroup.class})
    @Positive(message = "岗位ID必须为正数")
    private Long id;

    /**
     * 公司ID
     */
    @NotNull(message = "公司不能为空", groups = {AddGroup.class, EditGroup.class})
    @Positive(message = "公司ID必须为正数")
    private Long companyId;

    /**
     * 岗位名称
     */
    @NotBlank(message = "岗位名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 100, message = "岗位名称长度不能超过100个字符")
    private String jobName;

    /**
     * 岗位类型
     */
    @Size(max = 50, message = "岗位类型长度不能超过50个字符")
    private String jobType;

    /**
     * 工作城市
     */
    @Size(max = 50, message = "工作城市长度不能超过50个字符")
    private String city;

    /**
     * 薪资下限
     */
    @DecimalMin(value = "0", message = "薪资下限不能小于0")
    private BigDecimal salaryMin;

    /**
     * 薪资上限
     */
    @DecimalMin(value = "0", message = "薪资上限不能小于0")
    private BigDecimal salaryMax;

    /**
     * 学历要求
     */
    @Size(max = 30, message = "学历要求长度不能超过30个字符")
    private String educationRequired;

    /**
     * 经验要求
     */
    @Size(max = 50, message = "经验要求长度不能超过50个字符")
    private String experienceRequired;

    /**
     * 技术栈
     */
    @Size(max = 500, message = "技术栈长度不能超过500个字符")
    private String techStack;

    /**
     * JD链接
     */
    @Size(max = 500, message = "JD链接长度不能超过500个字符")
    private String jdUrl;

    /**
     * 投递截止时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deadlineTime;

    /**
     * 岗位状态
     */
    @Size(max = 30, message = "岗位状态长度不能超过30个字符")
    private String jobStatus;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    /**
     * 标签ID集合
     */
    private List<@Positive(message = "标签ID必须为正数") Long> tagIds;

}
