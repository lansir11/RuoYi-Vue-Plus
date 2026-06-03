package org.dromara.intern.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 求职统计图表项
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InternDashboardChartItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;

    private Long value;

}
