package com.huiyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huiyi.entity.Patient;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PatientMapper extends BaseMapper<Patient> {
}
