package com.huiyi.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.Account;
import com.huiyi.mapper.AccountMapper;
import com.huiyi.service.AccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Override
    public Account login(String uname, String pwd) {
        try {
            LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Account::getUname, uname)
                   .eq(Account::getPwd, DigestUtil.md5Hex(pwd));
            List<Account> list = list(wrapper);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            log.error("登录查询失败: uname={}", uname, e);
            throw new RuntimeException("登录失败，请稍后重试", e);
        }
    }

    @Override
    public void resetPassword(Long id) {
        Account account = new Account();
        account.setId(id);
        account.setPwd(DigestUtil.md5Hex("123456"));
        updateById(account);
    }
}
