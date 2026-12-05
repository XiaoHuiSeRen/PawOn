package com.pawon.authorization.Utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pawon.authorization.domain.SysPermission;
import com.pawon.authorization.domain.SysRolePermission;
import com.pawon.authorization.domain.SysUser;
import com.pawon.authorization.domain.SysUserRole;
import com.pawon.authorization.service.ISysPermissionService;
import com.pawon.authorization.service.ISysRolePermissionService;
import com.pawon.authorization.service.ISysUserRoleService;
import com.pawon.authorization.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 获取权限
 */
@Component
public class GetPermissionsUtil {

    @Autowired
    private ISysPermissionService sysPermissionService;

    @Autowired
    private ISysRolePermissionService sysRolePermissionService;

    @Autowired
    private ISysUserRoleService sysUserRoleService;

    public List<String> getPermissions(Long id) {
        // 查询用户角色
        List<Long> roleIds = sysUserRoleService.list(new LambdaQueryWrapper<SysUserRole>()
                .select(SysUserRole::getRoleId)
                .eq(SysUserRole::getUserId, id)
        ).stream().map(SysUserRole::getRoleId).toList();

        // 查询角色权限编号
        List<Long> permissionIds = sysRolePermissionService.list(new LambdaQueryWrapper<SysRolePermission>()
                .select(SysRolePermission::getPermissionId)
                .in(SysRolePermission::getRoleId, roleIds)
        ).stream().map(SysRolePermission::getPermissionId).toList();

        // 查询权限信息
        return sysPermissionService.list(new LambdaQueryWrapper<SysPermission>()
                .select(SysPermission::getPermCode)
                .in(SysPermission::getId, permissionIds)
        ).stream().map(SysPermission::getPermCode).toList();
    }
}
