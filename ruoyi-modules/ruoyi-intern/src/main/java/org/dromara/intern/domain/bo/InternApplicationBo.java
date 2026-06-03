package org.dromara.intern.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.intern.domain.InternApplication;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 投递记录业务对象 intern_application
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InternApplication.class, reverseConvertGenerate = false)
public class InternApplicationBo extends BaseEntity {

    /**
     * 投递ID
     */
    @NotNull(message = "投递ID不能为空", groups = {EditGroup.class})
    @Positive(message = "投递ID必须为正数")
    private Long id;

    /**
     * 公司ID
     */
    @NotNull(message = "公司不能为空", groups = {AddGroup.class, EditGroup.class})
    @Positive(message = "公司ID必须为正数")
    private Long companyId;

    /**
     * 岗位ID
     */
    @NotNull(message = "岗位不能为空", groups = {AddGroup.class, EditGroup.class})
    @Positive(message = "岗位ID必须为正数")
    private Long jobId;

    /**
     * 简历版本ID
     */
    @Positive(message = "简历ID必须为正数")
    private Long resumeId;

    /**
     * 投递渠道
     */
    @Size(max = 30, message = "投递渠道长度不能超过30个字符")
    private String applyChannel;

    /**
     * 投递时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;

    /**
     * 当前状态
     */
    @NotBlank(message = "当前状态不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 30, message = "当前状态长度不能超过30个字符")
    private String currentStatus;

    /**
     * 优先级
     */
    @Size(max = 10, message = "优先级长度不能超过10个字符")
    private String priority;

    /**
     * 期望薪资
     */
    @Size(max = 50, message = "期望薪资长度不能超过50个字符")
    private String expectedSalary;

    /**
     * 备注
     */
    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    private String remark;

}
