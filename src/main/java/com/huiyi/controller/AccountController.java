package com.huiyi.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.huiyi.common.result.R;
import com.huiyi.common.result.ResultCode;
import com.huiyi.dto.LoginDto;
import com.huiyi.entity.Account;
import com.huiyi.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public R<?> login(@Valid @RequestBody LoginDto loginDto) {
        Account account = accountService.login(loginDto.getUname(), loginDto.getPwd());
        if (account == null) {
            return R.fail(ResultCode.USERNAME_PWD_ERROR);
        }
        StpUtil.login(account.getId());
        return R.ok(StpUtil.getTokenInfo());
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R<?> logout() {
        StpUtil.logout();
        return R.ok();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public R<?> info() {
        Long accountId = StpUtil.getLoginIdAsLong();
        return R.ok(accountService.getById(accountId));
    }

    @Operation(summary = "重置密码")
    @PutMapping("/resetPwd/{id}")
    public R<?> resetPassword(@PathVariable Long id) {
        accountService.resetPassword(id);
        return R.ok();
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public R<?> add(@RequestBody Account account) {
        accountService.save(account);
        return R.ok();
    }

    @Operation(summary = "修改用户")
    @PutMapping
    public R<?> update(@RequestBody Account account) {
        accountService.updateById(account);
        return R.ok();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        accountService.removeById(id);
        return R.ok();
    }

    @Operation(summary = "分页查询用户")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(accountService.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size)));
    }
}
