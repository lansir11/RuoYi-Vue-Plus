package org.dromara.intern.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 简历版本对象 intern_resume
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("intern_resume")
public class InternResume extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 简历ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 简历名称
     */
    private String resumeName;

    /**
     * 目标岗位方向
     */
    private String targetDirection;

    /**
     * 文件地址
     */
    private String fileAddress;

    /**
     * 版本号
     */
    private String versionNo;

    /**
     * OSS文件ID
     */
    private Long ossId;

    /**
     * 附件ID
     */
    private Long attachmentId;

    /**
     * 是否默认（Y是 N否）
     */
    private String isDefault;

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
