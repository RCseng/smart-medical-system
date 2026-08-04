package com.huiyi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.huiyi.entity.Account;

public interface AccountService extends IService<Account> {
    Account login(String uname, String pwd);
    void resetPassword(Long id);
}
