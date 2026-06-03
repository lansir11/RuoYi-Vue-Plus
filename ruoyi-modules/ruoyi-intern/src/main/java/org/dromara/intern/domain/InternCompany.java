package org.dromara.intern.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 实习投递公司对象 intern_company
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("intern_company")
public class InternCompany extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 公司ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 公司简称
     */
    private String shortName;

    /**
     * 公司类型
     */
    private String companyType;

    /**
     * 所属行业
     */
    private String industry;

    /**
     * 官网地址
     */
    private String website;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 公司规模
     */
    private String companySize;

    /**
     * 融资阶段
     */
    private String financingStage;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
