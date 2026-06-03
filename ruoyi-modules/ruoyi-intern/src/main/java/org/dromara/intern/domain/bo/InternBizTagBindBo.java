package org.dromara.intern.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 业务标签绑定对象
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
public class InternBizTagBindBo {

    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @NotNull(message = "业务ID不能为空")
    @Positive(message = "业务ID必须为正数")
    private Long bizId;

    @Size(max = 50, message = "一次最多绑定50个标签")
    private List<@Positive(message = "标签ID必须为正数") Long> tagIds;

}
