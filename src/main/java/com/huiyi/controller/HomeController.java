package com.huiyi.controller;

import com.huiyi.common.result.R;
import com.huiyi.mapper.DoctorMapper;
import com.huiyi.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "主页数据面板")
@RestController
@RequestMapping("/home")
public class HomeController {

    @Autowired
    private DoctorService doctorService;
    @Autowired
    private DrugService drugService;
    @Autowired
    private DrugCompanyService drugCompanyService;
    @Autowired
    private SaleService saleService;
    @Autowired
    private MedicalPolicyService medicalPolicyService;
    @Autowired
    private CompanyPolicyService companyPolicyService;
    @Autowired
    private DoctorMapper doctorMapper;

    @Operation(summary = "获取主页统计数据")
    @GetMapping("/stats")
    @Cacheable(value = "home:stats", unless = "#result == null")
    public R<?> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("doctorCount", doctorService.count());
        data.put("drugCount", drugService.count());
        data.put("companyCount", drugCompanyService.count());
        data.put("saleCount", saleService.count());
        return R.ok(data);
    }

    @Operation(summary = "医师职称分布（柱状图）")
    @GetMapping("/doctorLevelStats")
    @Cacheable(value = "home:doctorLevelStats", unless = "#result == null")
    public R<?> doctorLevelStats() {
        return R.ok(doctorMapper.selectLevelStats());
    }

    @Operation(summary = "医院科室分布（饼状图）")
    @GetMapping("/hospitalStats")
    @Cacheable(value = "home:hospitalStats", unless = "#result == null")
    public R<?> hospitalStats() {
        return R.ok(doctorMapper.selectHospitalStats());
    }

    @Operation(summary = "获取最新医保政策")
    @GetMapping("/medicalPolicies")
    @Cacheable(value = "home:medicalPolicies", unless = "#result == null")
    public R<?> medicalPolicies() {
        return R.ok(medicalPolicyService.lambdaQuery()
                .orderByDesc(com.huiyi.entity.MedicalPolicy::getId)
                .last("limit 5").list());
    }

    @Operation(summary = "获取最新医药公司政策")
    @GetMapping("/companyPolicies")
    @Cacheable(value = "home:companyPolicies", unless = "#result == null")
    public R<?> companyPolicies() {
        return R.ok(companyPolicyService.lambdaQuery()
                .orderByDesc(com.huiyi.entity.CompanyPolicy::getId)
                .last("limit 5").list());
    }
}
