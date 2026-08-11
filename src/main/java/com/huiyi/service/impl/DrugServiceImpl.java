package com.huiyi.service.impl;

import com.huiyi.entity.Drug;
import com.huiyi.mapper.DrugMapper;
import com.huiyi.common.base.BaseServiceImpl;

import com.huiyi.service.DrugService;
import org.springframework.stereotype.Service;

@Service
public class DrugServiceImpl extends BaseServiceImpl<DrugMapper, Drug> implements DrugService {
}
