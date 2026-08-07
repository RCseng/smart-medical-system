package com.huiyi.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.annotation.AuditLog;
import com.huiyi.common.result.R;
import com.huiyi.common.result.ResultCode;
import com.huiyi.dto.LoginDto;
import com.huiyi.entity.Account;
import com.huiyi.entity.Premission;
import com.huiyi.service.AccountService;
import com.huiyi.service.PremissionService;
import com.huiyi.service.RolePermissionService;
import com.huiyi.utils.CaptchaCache;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private AccountService accountService;
    @Autowired
    private CaptchaCache captchaCache;
    @Autowired
    private PremissionService premissionService;
    @Autowired
    private RolePermissionService rolePermissionService;

    @AuditLog(module = "用户管理", action = "登录", description = "用户登录系统")
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public R<?> login(@Valid @RequestBody LoginDto loginDto) {
        // 校验验证码
        if (!captchaCache.verify(loginDto.getUuid(), loginDto.getCode())) {
            return R.fail(1002, "验证码错误或已过期");
        }
        Account account = accountService.login(loginDto.getUname(), loginDto.getPwd());
        if (account == null) {
            return R.fail(ResultCode.USERNAME_PWD_ERROR);
        }
        StpUtil.login(account.getId());
        return R.ok(StpUtil.getTokenInfo());
    }

    @AuditLog(module = "用户管理", action = "退出", description = "用户退出登录")
    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R<?> logout() {
        StpUtil.logout();
        return R.ok();
    }

    @Operation(summary = "获取当前用户信息（含权限）")
    @GetMapping("/info")
    public R<?> info() {
        Long accountId = StpUtil.getLoginIdAsLong();
        Account account = accountService.getById(accountId);
        if (account == null) {
            return R.fail(ResultCode.UNAUTHORIZED);
        }
        // 获取角色权限菜单
        List<Integer> perIds = rolePermissionService.lambdaQuery()
                .eq(com.huiyi.entity.RolePermission::getRoleName, account.getUtype())
                .list().stream()
                .map(com.huiyi.entity.RolePermission::getPerId)
                .collect(Collectors.toList());
        List<Premission> menus = perIds.isEmpty() ? List.of() : premissionService.listByIds(perIds);
        List<String> permissions = menus.stream()
                .map(Premission::getPath)
                .collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("account", account);
        result.put("permissions", permissions);
        return R.ok(result);
    }

    @Operation(summary = "获取当前用户菜单权限")
    @GetMapping("/menus")
    public R<?> menus() {
        Long accountId = StpUtil.getLoginIdAsLong();
        Account account = accountService.getById(accountId);
        if (account == null) {
            return R.fail(ResultCode.UNAUTHORIZED);
        }
        // 根据角色查询权限菜单
        List<Integer> perIds = rolePermissionService.lambdaQuery()
                .eq(com.huiyi.entity.RolePermission::getRoleName, account.getUtype())
                .list().stream()
                .map(com.huiyi.entity.RolePermission::getPerId)
                .collect(Collectors.toList());
        if (perIds.isEmpty()) {
            return R.ok(List.of());
        }
        List<Premission> menus = premissionService.listByIds(perIds);
        // 排序：父菜单在前
        menus.sort((a, b) -> {
            if (a.getLevel() == null || b.getLevel() == null) return 0;
            return a.getLevel().compareTo(b.getLevel());
        });
        return R.ok(menus);
    }

    @AuditLog(module = "用户管理", action = "修改", description = "重置用户密码")
    @Operation(summary = "重置密码")
    @PutMapping("/resetPwd/{id}")
    public R<?> resetPassword(@PathVariable Long id) {
        accountService.resetPassword(id);
        return R.ok();
    }

    @AuditLog(module = "用户管理", action = "新增", description = "新增用户")
    @Operation(summary = "新增用户")
    @PostMapping
    public R<?> add(@RequestBody Account account) {
        if (account.getPwd() != null && !account.getPwd().isEmpty()) {
            account.setPwd(DigestUtil.md5Hex(account.getPwd()));
        }
        accountService.save(account);
        return R.ok();
    }

    @AuditLog(module = "用户管理", action = "修改", description = "修改用户信息")
    @Operation(summary = "修改用户")
    @PutMapping
    public R<?> update(@RequestBody Account account) {
        if (account.getPwd() != null && !account.getPwd().isEmpty()) {
            account.setPwd(DigestUtil.md5Hex(account.getPwd()));
        }
        accountService.updateById(account);
        return R.ok();
    }

    @AuditLog(module = "用户管理", action = "删除", description = "删除用户")
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        accountService.removeById(id);
        return R.ok();
    }

    @Operation(summary = "分页查询用户")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Account::getUname, keyword)
                    .or().like(Account::getRealname, keyword)
                    .or().like(Account::getPhonenumber, keyword));
        }
        wrapper.orderByDesc(Account::getId);
        return R.ok(accountService.page(new Page<>(current, size), wrapper));
    }
}
