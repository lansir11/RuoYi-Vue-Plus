package org.dromara.intern.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.intern.domain.InternResume;

/**
 * 简历版本业务对象 intern_resume
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InternResume.class, reverseConvertGenerate = false)
public class InternResumeBo extends BaseEntity {

    /**
     * 简历ID
     */
    @NotNull(message = "简历ID不能为空", groups = {EditGroup.class})
    @Positive(message = "简历ID必须为正数")
    private Long id;

    /**
     * 简历名称
     */
    @NotBlank(message = "简历名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 100, message = "简历名称长度不能超过100个字符")
    private String resumeName;

    /**
     * 目标岗位方向
     */
    @NotBlank(message = "目标岗位方向不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 50, message = "目标岗位方向长度不能超过50个字符")
    private String targetDirection;

    /**
     * 文件地址
     */
    @Size(max = 500, message = "文件地址长度不能超过500个字符")
    private String fileAddress;

    /**
     * 版本号
     */
    @Size(max = 30, message = "版本号长度不能超过30个字符")
    private String versionNo;

    /**
     * OSS文件ID
     */
    @Positive(message = "OSS文件ID必须为正数")
    private Long ossId;

    /**
     * 附件ID
     */
    @Positive(message = "附件ID必须为正数")
    private Long attachmentId;

    /**
     * 是否默认（Y是 N否）
     */
    private String isDefault;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

}
