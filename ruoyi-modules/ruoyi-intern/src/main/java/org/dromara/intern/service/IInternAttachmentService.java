package org.dromara.intern.service;

import jakarta.servlet.http.HttpServletResponse;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.bo.InternAttachmentBo;
import org.dromara.intern.domain.vo.InternAttachmentVo;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

/**
 * 附件Service接口
 *
 * @author Codex
 * @date 2026-06-02
 */
public interface IInternAttachmentService {

    InternAttachmentVo queryById(Long id);

    TableDataInfo<InternAttachmentVo> queryPageList(InternAttachmentBo bo, PageQuery pageQuery);

    List<InternAttachmentVo> queryList(InternAttachmentBo bo);

    Boolean insertByBo(InternAttachmentBo bo);

    Boolean updateByBo(InternAttachmentBo bo);

    void download(Long id, HttpServletResponse response) throws IOException;

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
