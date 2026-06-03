package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.intern.domain.InternTag;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 标签视图对象 intern_tag
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternTag.class)
public class InternTagVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "标签ID")
    private Long id;

    @ExcelProperty(value = "标签名称")
    private String tagName;

    @ExcelProperty(value = "标签类型")
    private String tagType;

    @ExcelProperty(value = "标签颜色")
    private String color;

    @ExcelProperty(value = "显示顺序")
    private Integer sort;

    @ExcelProperty(value = "状态")
    private String status;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建者
     */
    private Long createBy;

}
