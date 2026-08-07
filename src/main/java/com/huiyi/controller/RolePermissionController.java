package com.huiyi.controller;

import com.huiyi.common.annotation.AuditLog;
import com.huiyi.common.result.R;
import com.huiyi.entity.RolePermission;
import com.huiyi.service.RolePermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "角色权限管理")
@RestController
@RequestMapping("/rolePermission")
public class RolePermissionController {

    @Autowired
    private RolePermissionService rolePermissionService;

    @Operation(summary = "查询角色的权限ID列表")
    @GetMapping("/role/{roleName}")
    public R<?> getByRole(@PathVariable String roleName) {
        List<Integer> perIds = rolePermissionService.lambdaQuery()
                .eq(RolePermission::getRoleName, roleName)
                .list().stream()
                .map(RolePermission::getPerId)
                .collect(Collectors.toList());
        return R.ok(perIds);
    }

    @AuditLog(module = "权限管理", action = "修改", description = "修改角色权限分配")
    @Operation(summary = "保存角色的权限（全量替换）")
    @PostMapping("/save")
    public R<?> save(@RequestBody Map<String, Object> body) {
        String roleName = (String) body.get("roleName");
        @SuppressWarnings("unchecked")
        List<Integer> perIds = (List<Integer>) body.get("perIds");

        // 先删除旧权限
        rolePermissionService.lambdaUpdate()
                .eq(RolePermission::getRoleName, roleName)
                .remove();

        // 再批量插入新权限
        if (perIds != null && !perIds.isEmpty()) {
            List<RolePermission> list = perIds.stream().map(perId -> {
                RolePermission rp = new RolePermission();
                rp.setRoleName(roleName);
                rp.setPerId(perId);
                return rp;
            }).collect(Collectors.toList());
            rolePermissionService.saveBatch(list);
        }

        return R.ok();
    }
}
