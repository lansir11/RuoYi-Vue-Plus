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
import org.dromara.intern.domain.InternAttachment;

/**
 * 附件业务对象 intern_attachment
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InternAttachment.class, reverseConvertGenerate = false)
public class InternAttachmentBo extends BaseEntity {

    @NotNull(message = "附件ID不能为空", groups = {EditGroup.class})
    @Positive(message = "附件ID必须为正数")
    private Long id;

    @NotBlank(message = "业务类型不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 30, message = "业务类型长度不能超过30个字符")
    private String bizType;

    @NotNull(message = "业务ID不能为空", groups = {AddGroup.class, EditGroup.class})
    @Positive(message = "业务ID必须为正数")
    private Long bizId;

    @Size(max = 30, message = "附件类型长度不能超过30个字符")
    private String attachmentType;

    @Positive(message = "OSS文件ID必须为正数")
    private Long ossId;

    @NotBlank(message = "附件名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 255, message = "附件名称长度不能超过255个字符")
    private String attachmentName;

    @Size(max = 255, message = "原始文件名长度不能超过255个字符")
    private String originalName;

    @Size(max = 20, message = "文件后缀长度不能超过20个字符")
    private String fileSuffix;

    @PositiveOrZero(message = "文件大小不能小于0")
    private Long fileSize;

    @Size(max = 500, message = "文件地址长度不能超过500个字符")
    private String fileUrl;

    @PositiveOrZero(message = "排序不能小于0")
    private Integer sort;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

}
