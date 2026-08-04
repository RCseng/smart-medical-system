package com.huiyi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.CompanyPolicy;
import com.huiyi.mapper.CompanyPolicyMapper;
import com.huiyi.service.CompanyPolicyService;
import org.springframework.stereotype.Service;

@Service
public class CompanyPolicyServiceImpl extends ServiceImpl<CompanyPolicyMapper, CompanyPolicy> implements CompanyPolicyService {
}
