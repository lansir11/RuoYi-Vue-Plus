package org.dromara.intern.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 实习岗位对象 intern_job
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("intern_job")
public class InternJob extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 岗位ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 公司ID
     */
    private Long companyId;

    /**
     * 岗位名称
     */
    private String jobName;

    /**
     * 岗位类型
     */
    private String jobType;

    /**
     * 工作城市
     */
    private String city;

    /**
     * 薪资下限
     */
    private BigDecimal salaryMin;

    /**
     * 薪资上限
     */
    private BigDecimal salaryMax;

    /**
     * 学历要求
     */
    private String educationRequired;

    /**
     * 经验要求
     */
    private String experienceRequired;

    /**
     * 技术栈
     */
    private String techStack;

    /**
     * JD链接
     */
    private String jdUrl;

    /**
     * 投递截止时间
     */
    private Date deadlineTime;

    /**
     * 岗位状态
     */
    private String jobStatus;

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
