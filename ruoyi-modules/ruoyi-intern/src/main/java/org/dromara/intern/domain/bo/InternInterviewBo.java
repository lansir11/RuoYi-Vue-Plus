package org.dromara.intern.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.intern.domain.InternInterview;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 面试记录业务对象 intern_interview
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InternInterview.class, reverseConvertGenerate = false)
public class InternInterviewBo extends BaseEntity {

    /**
     * 面试ID
     */
    @NotNull(message = "面试ID不能为空", groups = {EditGroup.class})
    @Positive(message = "面试ID必须为正数")
    private Long id;

    /**
     * 投递ID
     */
    @NotNull(message = "投递记录不能为空", groups = {AddGroup.class, EditGroup.class})
    @Positive(message = "投递ID必须为正数")
    private Long applicationId;

    /**
     * 轮次
     */
    @NotNull(message = "面试轮次不能为空", groups = {AddGroup.class, EditGroup.class})
    @Min(value = 1, message = "面试轮次必须大于0")
    private Integer roundNo;

    /**
     * 面试类型
     */
    @Size(max = 30, message = "面试类型长度不能超过30个字符")
    private String interviewType;

    /**
     * 面试时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date interviewTime;

    /**
     * 面试地点或会议链接
     */
    @Size(max = 255, message = "面试地点或会议链接长度不能超过255个字符")
    private String location;

    /**
     * 面试官
     */
    @Size(max = 100, message = "面试官长度不能超过100个字符")
    private String interviewer;

    /**
     * 面试问题
     */
    @Size(max = 4000, message = "面试问题长度不能超过4000个字符")
    private String questionNote;

    /**
     * 回答复盘
     */
    @Size(max = 4000, message = "回答复盘长度不能超过4000个字符")
    private String reviewNote;

    /**
     * 面试结果
     */
    @Size(max = 30, message = "面试结果长度不能超过30个字符")
    private String result;

    /**
     * 下次跟进时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date nextFollowTime;

    /**
     * 备注
     */
    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    private String remark;

}
