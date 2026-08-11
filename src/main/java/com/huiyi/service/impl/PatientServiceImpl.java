package com.huiyi.service.impl;

import com.huiyi.entity.Patient;
import com.huiyi.mapper.PatientMapper;
import com.huiyi.common.base.BaseServiceImpl;

import com.huiyi.service.PatientService;
import org.springframework.stereotype.Service;

@Service
public class PatientServiceImpl extends BaseServiceImpl<PatientMapper, Patient> implements PatientService {
}
