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
import org.dromara.intern.domain.InternCompany;

import java.util.List;

/**
 * 实习投递公司业务对象 intern_company
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InternCompany.class, reverseConvertGenerate = false)
public class InternCompanyBo extends BaseEntity {

    /**
     * 公司ID
     */
    @NotNull(message = "公司ID不能为空", groups = {EditGroup.class})
    @Positive(message = "公司ID必须为正数")
    private Long id;

    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 100, message = "公司名称长度不能超过100个字符")
    private String companyName;

    /**
     * 公司简称
     */
    @Size(max = 60, message = "公司简称长度不能超过60个字符")
    private String shortName;

    /**
     * 公司类型
     */
    @Size(max = 30, message = "公司类型长度不能超过30个字符")
    private String companyType;

    /**
     * 所属行业
     */
    @Size(max = 50, message = "所属行业长度不能超过50个字符")
    private String industry;

    /**
     * 官网地址
     */
    @Size(max = 255, message = "官网地址长度不能超过255个字符")
    private String website;

    /**
     * 所在城市
     */
    @Size(max = 50, message = "所在城市长度不能超过50个字符")
    private String city;

    /**
     * 公司规模
     */
    @Size(max = 30, message = "公司规模长度不能超过30个字符")
    private String companySize;

    /**
     * 融资阶段
     */
    @Size(max = 30, message = "融资阶段长度不能超过30个字符")
    private String financingStage;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    /**
     * 标签ID集合
     */
    private List<@Positive(message = "标签ID必须为正数") Long> tagIds;

}
