package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.intern.domain.InternAttachment;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 附件视图对象 intern_attachment
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternAttachment.class)
public class InternAttachmentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "附件ID")
    private Long id;

    @ExcelProperty(value = "业务类型")
    private String bizType;

    @ExcelProperty(value = "业务ID")
    private Long bizId;

    @ExcelProperty(value = "附件类型")
    private String attachmentType;

    private Long ossId;

    @ExcelProperty(value = "附件名称")
    private String attachmentName;

    @ExcelProperty(value = "原始文件名")
    private String originalName;

    @ExcelProperty(value = "文件后缀")
    private String fileSuffix;

    @ExcelProperty(value = "文件大小")
    private Long fileSize;

    @ExcelProperty(value = "文件地址")
    private String fileUrl;

    @ExcelProperty(value = "显示顺序")
    private Integer sort;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    private Long createBy;

    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "createBy")
    private String createByName;

}
