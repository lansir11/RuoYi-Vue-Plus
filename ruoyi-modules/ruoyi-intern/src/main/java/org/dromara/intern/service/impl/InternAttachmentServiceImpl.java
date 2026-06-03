package org.dromara.intern.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.intern.domain.InternApplication;
import org.dromara.intern.domain.InternAttachment;
import org.dromara.intern.domain.InternCompany;
import org.dromara.intern.domain.InternInterview;
import org.dromara.intern.domain.InternJob;
import org.dromara.intern.domain.InternResume;
import org.dromara.intern.domain.bo.InternAttachmentBo;
import org.dromara.intern.domain.vo.InternAttachmentVo;
import org.dromara.intern.mapper.InternApplicationMapper;
import org.dromara.intern.mapper.InternAttachmentMapper;
import org.dromara.intern.mapper.InternCompanyMapper;
import org.dromara.intern.mapper.InternInterviewMapper;
import org.dromara.intern.mapper.InternJobMapper;
import org.dromara.intern.mapper.InternResumeMapper;
import org.dromara.intern.service.IInternAttachmentService;
import org.dromara.intern.support.InternPermissionHelper;
import org.dromara.system.domain.vo.SysOssVo;
import org.dromara.system.service.ISysOssService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 附件Service业务层处理
 *
 * @author Codex
 * @date 2026-06-02
 */
@RequiredArgsConstructor
@Service
public class InternAttachmentServiceImpl implements IInternAttachmentService {

    private static final String BIZ_COMPANY = "company";
    private static final String BIZ_JOB = "job";
    private static final String BIZ_APPLICATION = "application";
    private static final String BIZ_INTERVIEW = "interview";
    private static final String BIZ_RESUME = "resume";
    private static final Set<String> ALLOW_BIZ_TYPE = Set.of(BIZ_COMPANY, BIZ_JOB, BIZ_APPLICATION, BIZ_INTERVIEW, BIZ_RESUME);
    private static final Set<String> ALLOW_ATTACHMENT_TYPE = Set.of("resume", "jd", "interview", "review", "other");

    private final InternAttachmentMapper baseMapper;
    private final InternCompanyMapper internCompanyMapper;
    private final InternJobMapper internJobMapper;
    private final InternApplicationMapper internApplicationMapper;
    private final InternInterviewMapper internInterviewMapper;
    private final InternResumeMapper internResumeMapper;
    private final ISysOssService ossService;

    @Override
    public InternAttachmentVo queryById(Long id) {
        InternAttachmentVo vo = baseMapper.selectVoById(id);
        if (vo != null) {
            InternPermissionHelper.checkOwner(vo.getCreateBy(), "无权限访问该附件");
        }
        return vo;
    }

    @Override
    public TableDataInfo<InternAttachmentVo> queryPageList(InternAttachmentBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<InternAttachment> lqw = buildQueryWrapper(bo);
        Page<InternAttachmentVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<InternAttachmentVo> queryList(InternAttachmentBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<InternAttachment> buildQueryWrapper(InternAttachmentBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<InternAttachment> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getAttachmentName()), InternAttachment::getAttachmentName, bo.getAttachmentName());
        lqw.eq(StringUtils.isNotBlank(bo.getBizType()), InternAttachment::getBizType, bo.getBizType());
        lqw.eq(bo.getBizId() != null, InternAttachment::getBizId, bo.getBizId());
        lqw.eq(StringUtils.isNotBlank(bo.getAttachmentType()), InternAttachment::getAttachmentType, bo.getAttachmentType());
        if (!InternPermissionHelper.isAdmin()) {
            lqw.eq(InternAttachment::getCreateBy, InternPermissionHelper.getUserId());
        }
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
            InternAttachment::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        lqw.orderByAsc(InternAttachment::getSort);
        lqw.orderByDesc(InternAttachment::getCreateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(InternAttachmentBo bo) {
        InternAttachment add = MapstructUtils.convert(bo, InternAttachment.class);
        validEntityBeforeSave(add);
        fillOssInfo(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(InternAttachmentBo bo) {
        InternAttachment old = baseMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("附件不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限修改该附件");
        InternAttachment update = MapstructUtils.convert(bo, InternAttachment.class);
        validEntityBeforeSave(update);
        fillOssInfo(update);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public void download(Long id, HttpServletResponse response) throws IOException {
        InternAttachment attachment = baseMapper.selectById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在或已删除");
        }
        InternPermissionHelper.checkOwner(attachment.getCreateBy(), "无权限下载该附件");
        if (attachment.getOssId() != null) {
            ossService.download(attachment.getOssId(), response);
            return;
        }
        if (StringUtils.isNotBlank(attachment.getFileUrl())) {
            response.sendRedirect(attachment.getFileUrl());
            return;
        }
        throw new ServiceException("附件没有可下载的文件地址");
    }

    private void validEntityBeforeSave(InternAttachment entity) {
        if (entity == null) {
            throw new ServiceException("附件数据不能为空");
        }
        validateBiz(entity.getBizType(), entity.getBizId());
        if (StringUtils.isBlank(entity.getAttachmentType())) {
            entity.setAttachmentType("other");
        }
        if (!ALLOW_ATTACHMENT_TYPE.contains(entity.getAttachmentType())) {
            throw new ServiceException("附件类型不合法");
        }
        if (entity.getFileSize() != null && entity.getFileSize() < 0) {
            throw new ServiceException("文件大小不能小于0");
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getSort() < 0) {
            throw new ServiceException("附件排序不能小于0");
        }
    }

    private void fillOssInfo(InternAttachment entity) {
        if (entity.getOssId() == null) {
            return;
        }
        SysOssVo oss = ossService.getById(entity.getOssId());
        if (oss == null) {
            throw new ServiceException("OSS文件不存在");
        }
        if (StringUtils.isBlank(entity.getAttachmentName())) {
            entity.setAttachmentName(StringUtils.isNotBlank(oss.getOriginalName()) ? oss.getOriginalName() : oss.getFileName());
        }
        if (StringUtils.isBlank(entity.getOriginalName())) {
            entity.setOriginalName(oss.getOriginalName());
        }
        if (StringUtils.isBlank(entity.getFileSuffix())) {
            entity.setFileSuffix(oss.getFileSuffix());
        }
        if (StringUtils.isBlank(entity.getFileUrl())) {
            entity.setFileUrl(oss.getUrl());
        }
    }

    private void validateBiz(String bizType, Long bizId) {
        if (!ALLOW_BIZ_TYPE.contains(bizType)) {
            throw new ServiceException("业务类型不合法");
        }
        if (bizId == null) {
            throw new ServiceException("业务ID不能为空");
        }
        checkBizOwner(bizType, bizId);
        switch (bizType) {
            case BIZ_COMPANY -> validateExists(internCompanyMapper.selectById(bizId), "关联公司不存在或已删除");
            case BIZ_JOB -> validateExists(internJobMapper.selectById(bizId), "关联岗位不存在或已删除");
            case BIZ_APPLICATION -> validateExists(internApplicationMapper.selectById(bizId), "关联投递记录不存在或已删除");
            case BIZ_INTERVIEW -> validateExists(internInterviewMapper.selectById(bizId), "关联面试记录不存在或已删除");
            case BIZ_RESUME -> validateExists(internResumeMapper.selectById(bizId), "关联简历版本不存在或已删除");
            default -> throw new ServiceException("业务类型不合法");
        }
    }

    private void validateExists(Object entity, String message) {
        if (entity == null) {
            throw new ServiceException(message);
        }
    }

    private void checkBizOwner(String bizType, Long bizId) {
        switch (bizType) {
            case BIZ_COMPANY -> checkOwner(internCompanyMapper.selectById(bizId), "公司不存在或已删除", "无权限绑定该公司附件");
            case BIZ_JOB -> checkOwner(internJobMapper.selectById(bizId), "岗位不存在或已删除", "无权限绑定该岗位附件");
            case BIZ_APPLICATION -> checkOwner(internApplicationMapper.selectById(bizId), "投递记录不存在或已删除", "无权限绑定该投递附件");
            case BIZ_INTERVIEW -> checkOwner(internInterviewMapper.selectById(bizId), "面试记录不存在或已删除", "无权限绑定该面试附件");
            case BIZ_RESUME -> checkOwner(internResumeMapper.selectById(bizId), "简历版本不存在或已删除", "无权限绑定该简历附件");
            default -> throw new ServiceException("业务类型不合法");
        }
    }

    private void checkOwner(Object entity, String emptyMessage, String permissionMessage) {
        validateExists(entity, emptyMessage);
        if (entity instanceof InternCompany company) {
            InternPermissionHelper.checkOwner(company.getCreateBy(), permissionMessage);
        } else if (entity instanceof InternJob job) {
            InternPermissionHelper.checkOwner(job.getCreateBy(), permissionMessage);
        } else if (entity instanceof InternApplication application) {
            InternPermissionHelper.checkOwner(application.getCreateBy(), permissionMessage);
        } else if (entity instanceof InternInterview interview) {
            InternPermissionHelper.checkOwner(interview.getCreateBy(), permissionMessage);
        } else if (entity instanceof InternResume resume) {
            InternPermissionHelper.checkOwner(resume.getCreateBy(), permissionMessage);
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<InternAttachment> list = baseMapper.selectByIds(ids);
        if (isValid && list.size() != ids.size()) {
            throw new ServiceException("存在无效附件数据，无法删除");
        }
        if (!InternPermissionHelper.isAdmin()) {
            list.forEach(item -> InternPermissionHelper.checkOwner(item.getCreateBy(), "无权限删除该附件"));
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

}
