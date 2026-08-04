package com.huiyi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.Premission;
import com.huiyi.mapper.PremissionMapper;
import com.huiyi.service.PremissionService;
import org.springframework.stereotype.Service;

@Service
public class PremissionServiceImpl extends ServiceImpl<PremissionMapper, Premission> implements PremissionService {
}
