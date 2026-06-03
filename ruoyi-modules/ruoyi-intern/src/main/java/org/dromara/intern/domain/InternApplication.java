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
 * 投递记录对象 intern_application
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("intern_application")
public class InternApplication extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 投递ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 公司ID
     */
    private Long companyId;

    /**
     * 岗位ID
     */
    private Long jobId;

    /**
     * 简历版本ID
     */
    private Long resumeId;

    /**
     * 投递渠道
     */
    private String applyChannel;

    /**
     * 投递时间
     */
    private Date applyTime;

    /**
     * 当前状态
     */
    private String currentStatus;

    /**
     * 优先级
     */
    private String priority;

    /**
     * 期望薪资
     */
    private String expectedSalary;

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
