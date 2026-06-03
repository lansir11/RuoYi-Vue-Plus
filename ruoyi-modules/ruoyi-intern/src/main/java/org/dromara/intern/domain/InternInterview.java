package org.dromara.intern.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 面试记录对象 intern_interview
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("intern_interview")
public class InternInterview extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 面试ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 投递ID
     */
    private Long applicationId;

    /**
     * 轮次
     */
    private Integer roundNo;

    /**
     * 面试类型
     */
    private String interviewType;

    /**
     * 面试时间
     */
    private Date interviewTime;

    /**
     * 面试地点或会议链接
     */
    private String location;

    /**
     * 面试官
     */
    private String interviewer;

    /**
     * 面试问题
     */
    private String questionNote;

    /**
     * 回答复盘
     */
    private String reviewNote;

    /**
     * 面试结果
     */
    private String result;

    /**
     * 下次跟进时间
     */
    private Date nextFollowTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
