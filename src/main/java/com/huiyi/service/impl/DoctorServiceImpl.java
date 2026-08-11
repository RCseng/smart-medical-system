package com.huiyi.service.impl;

import com.huiyi.entity.Doctor;
import com.huiyi.mapper.DoctorMapper;
import com.huiyi.common.base.BaseServiceImpl;

import com.huiyi.service.DoctorService;
import org.springframework.stereotype.Service;

@Service
public class DoctorServiceImpl extends BaseServiceImpl<DoctorMapper, Doctor> implements DoctorService {
}
