package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.intern.domain.InternCompany;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 实习投递公司视图对象 intern_company
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternCompany.class)
public class InternCompanyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 公司ID
     */
    @ExcelProperty(value = "公司ID")
    private Long id;

    /**
     * 公司名称
     */
    @ExcelProperty(value = "公司名称")
    private String companyName;

    /**
     * 公司简称
     */
    @ExcelProperty(value = "公司简称")
    private String shortName;

    /**
     * 公司类型
     */
    @ExcelProperty(value = "公司类型")
    private String companyType;

    /**
     * 所属行业
     */
    @ExcelProperty(value = "所属行业")
    private String industry;

    /**
     * 官网地址
     */
    @ExcelProperty(value = "官网地址")
    private String website;

    /**
     * 所在城市
     */
    @ExcelProperty(value = "所在城市")
    private String city;

    /**
     * 公司规模
     */
    @ExcelProperty(value = "公司规模")
    private String companySize;

    /**
     * 融资阶段
     */
    @ExcelProperty(value = "融资阶段")
    private String financingStage;

    /**
     * 状态（0正常 1停用）
     */
    @ExcelProperty(value = "状态")
    private String status;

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

    /**
     * 标签列表
     */
    private List<InternTagVo> tags;

}
