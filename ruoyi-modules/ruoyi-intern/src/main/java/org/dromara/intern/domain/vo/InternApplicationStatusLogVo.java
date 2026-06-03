package org.dromara.intern.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.intern.domain.InternApplicationStatusLog;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 投递状态变更日志视图对象 intern_application_status_log
 *
 * @author Codex
 * @date 2026-06-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InternApplicationStatusLog.class)
public class InternApplicationStatusLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "日志ID")
    private Long id;

    @ExcelProperty(value = "投递ID")
    private Long applicationId;

    @ExcelProperty(value = "变更前状态")
    private String fromStatus;

    @ExcelProperty(value = "变更后状态")
    private String toStatus;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "变更时间")
    private Date changeTime;

    private Long operatorId;

    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "operatorId")
    private String operatorName;

    @ExcelProperty(value = "变更原因")
    private String changeReason;

    @ExcelProperty(value = "说明")
    private String note;

}
