package com.huiyi.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.Account;
import com.huiyi.mapper.AccountMapper;
import com.huiyi.service.AccountService;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Override
    public Account login(String uname, String pwd) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Account::getUname, uname)
               .eq(Account::getPwd, DigestUtil.md5Hex(pwd));
        return getOne(wrapper);
    }

    @Override
    public void resetPassword(Long id) {
        Account account = new Account();
        account.setId(id);
        account.setPwd(DigestUtil.md5Hex("123456"));
        updateById(account);
    }
}
