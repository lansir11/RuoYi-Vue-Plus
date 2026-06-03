package org.dromara.intern.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 投递状态流转业务对象
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
public class InternApplicationStatusBo {

    /**
     * 投递ID
     */
    @NotNull(message = "投递ID不能为空")
    @Positive(message = "投递ID必须为正数")
    private Long id;

    /**
     * 目标状态
     */
    @NotBlank(message = "目标状态不能为空")
    @Size(max = 30, message = "目标状态长度不能超过30个字符")
    private String toStatus;

    /**
     * 变更原因
     */
    @Size(max = 255, message = "变更原因长度不能超过255个字符")
    private String changeReason;

    /**
     * 说明
     */
    @Size(max = 1000, message = "说明长度不能超过1000个字符")
    private String note;

}
