package com.huiyi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.DrugCompany;
import com.huiyi.mapper.DrugCompanyMapper;
import com.huiyi.service.DrugCompanyService;
import org.springframework.stereotype.Service;

@Service
public class DrugCompanyServiceImpl extends ServiceImpl<DrugCompanyMapper, DrugCompany> implements DrugCompanyService {
}
