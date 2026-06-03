package org.dromara.intern.support;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;

import java.util.Objects;

/**
 * 实习投递业务权限辅助。
 *
 * @author Codex
 */
public final class InternPermissionHelper {

    private InternPermissionHelper() {
    }

    public static boolean isAdmin() {
        return LoginHelper.isSuperAdmin() || LoginHelper.isTenantAdmin();
    }

    public static Long getUserId() {
        return LoginHelper.getUserId();
    }

    public static void checkOwner(Long createBy, String message) {
        if (!isAdmin() && !Objects.equals(createBy, getUserId())) {
            throw new ServiceException(message);
        }
    }

}
