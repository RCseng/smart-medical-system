package com.huiyi.service.impl;

import com.huiyi.entity.Material;
import com.huiyi.mapper.MaterialMapper;
import com.huiyi.common.base.BaseServiceImpl;

import com.huiyi.service.MaterialService;
import org.springframework.stereotype.Service;

@Service
public class MaterialServiceImpl extends BaseServiceImpl<MaterialMapper, Material> implements MaterialService {
}
