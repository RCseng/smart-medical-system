package com.huiyi.service.impl;

import com.huiyi.entity.AuditLog;
import com.huiyi.mapper.AuditLogMapper;
import com.huiyi.common.base.BaseServiceImpl;

import com.huiyi.service.AuditLogService;
import org.springframework.stereotype.Service;

@Service
public class AuditLogServiceImpl extends BaseServiceImpl<AuditLogMapper, AuditLog> implements AuditLogService {
}
