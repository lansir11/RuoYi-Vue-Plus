package org.dromara.intern.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.intern.domain.InternAttachment;
import org.dromara.intern.domain.InternResume;
import org.dromara.intern.domain.bo.InternResumeBo;
import org.dromara.intern.domain.vo.InternResumeVo;
import org.dromara.intern.mapper.InternAttachmentMapper;
import org.dromara.intern.mapper.InternResumeMapper;
import org.dromara.intern.service.IInternResumeService;
import org.dromara.intern.support.InternPermissionHelper;
import org.dromara.system.domain.vo.SysOssVo;
import org.dromara.system.service.ISysOssService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 简历版本Service业务层处理
 *
 * @author Codex
 * @date 2026-06-01
 */
@RequiredArgsConstructor
@Service
public class InternResumeServiceImpl implements IInternResumeService {

    private static final String DEFAULT_YES = "Y";
    private static final String DEFAULT_NO = "N";
    private static final Set<String> ALLOW_DEFAULT = Set.of(DEFAULT_YES, DEFAULT_NO);

    private final InternResumeMapper baseMapper;
    private final InternAttachmentMapper internAttachmentMapper;
    private final ISysOssService sysOssService;

    @Override
    public InternResumeVo queryById(Long id) {
        InternResumeVo vo = baseMapper.selectVoById(id);
        if (vo != null) {
            InternPermissionHelper.checkOwner(vo.getCreateBy(), "无权限访问该简历版本");
        }
        return vo;
    }

    @Override
    public TableDataInfo<InternResumeVo> queryPageList(InternResumeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<InternResume> lqw = buildQueryWrapper(bo);
        Page<InternResumeVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<InternResumeVo> queryList(InternResumeBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<InternResume> buildQueryWrapper(InternResumeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<InternResume> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getResumeName()), InternResume::getResumeName, bo.getResumeName());
        lqw.eq(StringUtils.isNotBlank(bo.getTargetDirection()), InternResume::getTargetDirection, bo.getTargetDirection());
        lqw.eq(StringUtils.isNotBlank(bo.getVersionNo()), InternResume::getVersionNo, bo.getVersionNo());
        lqw.eq(StringUtils.isNotBlank(bo.getIsDefault()), InternResume::getIsDefault, bo.getIsDefault());
        if (!InternPermissionHelper.isAdmin()) {
            lqw.eq(InternResume::getCreateBy, InternPermissionHelper.getUserId());
        }
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
            InternResume::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        lqw.orderByDesc(InternResume::getIsDefault);
        lqw.orderByDesc(InternResume::getCreateTime);
        return lqw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(InternResumeBo bo) {
        InternResume add = MapstructUtils.convert(bo, InternResume.class);
        validEntityBeforeSave(add, InternPermissionHelper.getUserId());
        if (DEFAULT_YES.equals(add.getIsDefault())) {
            clearDefaultResume(LoginHelper.getUserId(), add.getTargetDirection(), null);
        }
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(InternResumeBo bo) {
        InternResume update = MapstructUtils.convert(bo, InternResume.class);
        InternResume old = baseMapper.selectById(update.getId());
        if (old == null) {
            throw new ServiceException("简历版本不存在或已删除");
        }
        InternPermissionHelper.checkOwner(old.getCreateBy(), "无权限修改该简历版本");
        validEntityBeforeSave(update, resolveOwnerId(old));
        if (DEFAULT_YES.equals(update.getIsDefault())) {
            clearDefaultResume(resolveOwnerId(old), update.getTargetDirection(), update.getId());
        }
        return baseMapper.updateById(update) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean setDefault(Long id) {
        InternResume resume = baseMapper.selectById(id);
        if (resume == null) {
            throw new ServiceException("简历版本不存在或已删除");
        }
        InternPermissionHelper.checkOwner(resume.getCreateBy(), "无权限设置该简历版本");
        clearDefaultResume(resolveOwnerId(resume), resume.getTargetDirection(), resume.getId());
        InternResume update = new InternResume();
        update.setId(id);
        update.setIsDefault(DEFAULT_YES);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前校验并补全文件地址。
     */
    private void validEntityBeforeSave(InternResume entity, Long ownerId) {
        if (entity == null) {
            throw new ServiceException("简历版本数据不能为空");
        }
        if (StringUtils.isBlank(entity.getIsDefault())) {
            entity.setIsDefault(DEFAULT_NO);
        }
        if (!ALLOW_DEFAULT.contains(entity.getIsDefault())) {
            throw new ServiceException("默认简历标识不合法");
        }
        if (entity.getOssId() != null) {
            SysOssVo oss = sysOssService.getById(entity.getOssId());
            if (oss == null) {
                throw new ServiceException("上传文件不存在或已删除");
            }
            entity.setFileAddress(oss.getUrl());
        }
        if (entity.getAttachmentId() != null) {
            InternAttachment attachment = internAttachmentMapper.selectById(entity.getAttachmentId());
            if (attachment == null) {
                throw new ServiceException("绑定附件不存在或已删除");
            }
            InternPermissionHelper.checkOwner(attachment.getCreateBy(), "无权限绑定该附件");
        }
        LambdaQueryWrapper<InternResume> lqw = Wrappers.lambdaQuery();
        lqw.eq(InternResume::getResumeName, entity.getResumeName());
        lqw.eq(InternResume::getTargetDirection, entity.getTargetDirection());
        lqw.eq(InternResume::getCreateBy, ownerId);
        lqw.eq(StringUtils.isNotBlank(entity.getVersionNo()), InternResume::getVersionNo, entity.getVersionNo());
        lqw.ne(entity.getId() != null, InternResume::getId, entity.getId());
        if (baseMapper.exists(lqw)) {
            throw new ServiceException("同一岗位方向下已存在同名简历版本");
        }
    }

    private void clearDefaultResume(Long ownerId, String targetDirection, Long excludeId) {
        LambdaUpdateWrapper<InternResume> luw = Wrappers.lambdaUpdate();
        luw.set(InternResume::getIsDefault, DEFAULT_NO);
        luw.eq(InternResume::getCreateBy, ownerId);
        luw.eq(InternResume::getTargetDirection, targetDirection);
        luw.eq(InternResume::getIsDefault, DEFAULT_YES);
        luw.ne(excludeId != null, InternResume::getId, excludeId);
        baseMapper.update(null, luw);
    }

    private Long resolveOwnerId(InternResume resume) {
        return resume.getCreateBy() == null ? LoginHelper.getUserId() : resume.getCreateBy();
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<InternResume> list = baseMapper.selectByIds(ids);
        if (isValid && list.size() != ids.size()) {
            throw new ServiceException("存在无效简历版本数据，无法删除");
        }
        if (!InternPermissionHelper.isAdmin()) {
            list.forEach(item -> InternPermissionHelper.checkOwner(item.getCreateBy(), "无权限删除该简历版本"));
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

}
