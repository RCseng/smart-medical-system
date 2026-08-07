package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.annotation.AuditLog;
import com.huiyi.common.result.R;
import com.huiyi.entity.Patient;
import com.huiyi.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "患者管理")
@RestController
@RequestMapping("/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Operation(summary = "分页查询患者")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Patient> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Patient::getPname, keyword);
        }
        wrapper.orderByDesc(Patient::getId);
        return R.ok(patientService.page(new Page<>(current, size), wrapper));
    }

    @AuditLog(module = "患者管理", action = "新增", description = "新增患者")
    @Operation(summary = "新增患者")
    @PostMapping
    public R<?> add(@RequestBody Patient patient) {
        patientService.save(patient);
        return R.ok();
    }

    @AuditLog(module = "患者管理", action = "修改", description = "修改患者信息")
    @Operation(summary = "修改患者")
    @PutMapping
    public R<?> update(@RequestBody Patient patient) {
        patientService.updateById(patient);
        return R.ok();
    }

    @AuditLog(module = "患者管理", action = "删除", description = "删除患者")
    @Operation(summary = "删除患者")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Integer id) {
        patientService.removeById(id);
        return R.ok();
    }
}
