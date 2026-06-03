package org.dromara.intern.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 每周投递趋势
 *
 * @author Codex
 * @date 2026-06-02
 */
@Data
public class InternDashboardTrendVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String weekLabel;

    private Long count;

}
