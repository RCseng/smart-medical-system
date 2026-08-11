package com.huiyi.service.impl;

import com.huiyi.entity.City;
import com.huiyi.mapper.CityMapper;
import com.huiyi.common.base.BaseServiceImpl;

import com.huiyi.service.CityService;
import org.springframework.stereotype.Service;

@Service
public class CityServiceImpl extends BaseServiceImpl<CityMapper, City> implements CityService {
}
