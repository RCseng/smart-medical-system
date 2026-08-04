package com.huiyi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.TreatType;
import com.huiyi.mapper.TreatTypeMapper;
import com.huiyi.service.TreatTypeService;
import org.springframework.stereotype.Service;

@Service
public class TreatTypeServiceImpl extends ServiceImpl<TreatTypeMapper, TreatType> implements TreatTypeService {
}
