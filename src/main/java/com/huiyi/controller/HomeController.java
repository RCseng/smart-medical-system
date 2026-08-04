package com.huiyi.controller;

import com.huiyi.common.result.R;
import com.huiyi.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Operation(summary = "获取主页统计数据")
    @GetMapping("/stats")
    public R<?> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("doctorCount", doctorService.count());
        data.put("drugCount", drugService.count());
        data.put("companyCount", drugCompanyService.count());
        data.put("saleCount", saleService.count());
        return R.ok(data);
    }

    @Operation(summary = "获取最新医保政策")
    @GetMapping("/medicalPolicies")
    public R<?> medicalPolicies() {
        return R.ok(medicalPolicyService.list());
    }

    @Operation(summary = "获取最新医药公司政策")
    @GetMapping("/companyPolicies")
    public R<?> companyPolicies() {
        return R.ok(companyPolicyService.list());
    }
}
