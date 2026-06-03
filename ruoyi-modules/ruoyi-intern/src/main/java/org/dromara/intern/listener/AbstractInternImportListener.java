package org.dromara.intern.listener;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HtmlUtil;
import cn.idev.excel.context.AnalysisContext;
import cn.idev.excel.event.AnalysisEventListener;
import cn.idev.excel.exception.ExcelDataConvertException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.excel.core.ExcelListener;
import org.dromara.common.excel.core.ExcelResult;

import java.util.Collections;
import java.util.List;

/**
 * 实习投递业务通用导入监听器。
 *
 * @author Codex
 */
@Slf4j
public abstract class AbstractInternImportListener<T> extends AnalysisEventListener<T> implements ExcelListener<T> {

    private int successNum = 0;
    private int failureNum = 0;
    private final StringBuilder successMsg = new StringBuilder();
    private final StringBuilder failureMsg = new StringBuilder();

    @Override
    public void invoke(T data, AnalysisContext context) {
        int rowNum = context.readRowHolder().getRowIndex() + 1;
        String safeRowName = HtmlUtil.cleanHtmlTag(StrUtil.blankToDefault(rowName(data), "数据"));
        try {
            ValidatorUtils.validate(data);
            importRow(data);
            successNum++;
            successMsg.append("<br/>").append(successNum).append("、第 ").append(rowNum).append(" 行 ")
                .append(safeRowName).append(" 导入成功");
        } catch (Exception e) {
            failureNum++;
            String message = resolveMessage(e);
            failureMsg.append("<br/>").append(failureNum).append("、第 ").append(rowNum).append(" 行 ")
                .append(safeRowName).append(" 导入失败：").append(message);
            log.error("第{}行导入失败: {}", rowNum, message, e);
        }
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        failureNum++;
        String message;
        if (exception instanceof ExcelDataConvertException convertException) {
            message = StrUtil.format("第{}行第{}列解析异常", convertException.getRowIndex() + 1, convertException.getColumnIndex() + 1);
        } else {
            message = resolveMessage(exception);
        }
        failureMsg.append("<br/>").append(failureNum).append("、").append(message);
        log.error("Excel导入解析异常: {}", message, exception);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // no-op
    }

    @Override
    public ExcelResult<T> getExcelResult() {
        return new ExcelResult<>() {

            @Override
            public String getAnalysis() {
                if (failureNum > 0) {
                    failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
                    throw new ServiceException(failureMsg.toString());
                }
                successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
                return successMsg.toString();
            }

            @Override
            public List<T> getList() {
                return Collections.emptyList();
            }

            @Override
            public List<String> getErrorList() {
                return Collections.emptyList();
            }
        };
    }

    protected abstract void importRow(T data);

    protected abstract String rowName(T data);

    protected String resolveMessage(Exception e) {
        if (e instanceof ConstraintViolationException cvException) {
            return StreamUtils.join(cvException.getConstraintViolations(), ConstraintViolation::getMessage, ", ");
        }
        return e.getMessage();
    }

}
