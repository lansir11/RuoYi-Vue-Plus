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
 * 投递状态变更日志对象 intern_application_status_log
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("intern_application_status_log")
public class InternApplicationStatusLog extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 投递ID
     */
    private Long applicationId;

    /**
     * 变更前状态
     */
    private String fromStatus;

    /**
     * 变更后状态
     */
    private String toStatus;

    /**
     * 变更时间
     */
    private Date changeTime;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 变更原因
     */
    private String changeReason;

    /**
     * 说明
     */
    private String note;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
