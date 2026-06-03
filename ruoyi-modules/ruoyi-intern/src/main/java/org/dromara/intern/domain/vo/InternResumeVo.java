package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.intern.domain.InternResume;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 简历版本视图对象 intern_resume
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternResume.class)
public class InternResumeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 简历ID
     */
    @ExcelProperty(value = "简历ID")
    private Long id;

    /**
     * 简历名称
     */
    @ExcelProperty(value = "简历名称")
    private String resumeName;

    /**
     * 目标岗位方向
     */
    @ExcelProperty(value = "目标岗位方向")
    private String targetDirection;

    /**
     * 文件地址
     */
    @ExcelProperty(value = "文件地址")
    private String fileAddress;

    /**
     * 版本号
     */
    @ExcelProperty(value = "版本号")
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
    @ExcelProperty(value = "是否默认")
    private String isDefault;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建人账号
     */
    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "createBy")
    private String createByName;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 更新人
     */
    private Long updateBy;

    /**
     * 更新人账号
     */
    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "updateBy")
    private String updateByName;

}
