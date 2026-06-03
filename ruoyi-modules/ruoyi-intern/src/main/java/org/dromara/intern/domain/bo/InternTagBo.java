package org.dromara.intern.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.intern.domain.InternTag;

/**
 * 标签业务对象 intern_tag
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InternTag.class, reverseConvertGenerate = false)
public class InternTagBo extends BaseEntity {

    @NotNull(message = "标签ID不能为空", groups = {EditGroup.class})
    @Positive(message = "标签ID必须为正数")
    private Long id;

    @NotBlank(message = "标签名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 50, message = "标签名称长度不能超过50个字符")
    private String tagName;

    @NotBlank(message = "标签类型不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 30, message = "标签类型长度不能超过30个字符")
    private String tagType;

    @Size(max = 30, message = "标签颜色长度不能超过30个字符")
    private String color;

    @PositiveOrZero(message = "排序不能小于0")
    private Integer sort;

    private String status;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

}
