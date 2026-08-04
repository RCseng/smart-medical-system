package com.huiyi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.MedicalPolicy;
import com.huiyi.mapper.MedicalPolicyMapper;
import com.huiyi.service.MedicalPolicyService;
import org.springframework.stereotype.Service;

@Service
public class MedicalPolicyServiceImpl extends ServiceImpl<MedicalPolicyMapper, MedicalPolicy> implements MedicalPolicyService {
}
