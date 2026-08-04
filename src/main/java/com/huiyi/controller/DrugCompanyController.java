package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.result.R;
import com.huiyi.entity.CompanyPolicy;
import com.huiyi.entity.DrugCompany;
import com.huiyi.service.CompanyPolicyService;
import com.huiyi.service.DrugCompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "医药公司管理")
@RestController
@RequestMapping("/drugCompany")
public class DrugCompanyController {

    @Autowired
    private DrugCompanyService drugCompanyService;
    @Autowired
    private CompanyPolicyService companyPolicyService;

    // ========== 公司管理 ==========

    @Operation(summary = "分页查询医药公司")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<DrugCompany> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(DrugCompany::getCompanyName, keyword).or().like(DrugCompany::getCompanyPhone, keyword));
        }
        wrapper.orderByDesc(DrugCompany::getCompanyId);
        return R.ok(drugCompanyService.page(new Page<>(current, size), wrapper));
    }

    @Operation(summary = "查询所有医药公司(下拉列表)")
    @GetMapping("/list")
    public R<?> list() {
        return R.ok(drugCompanyService.lambdaQuery()
                .select(com.huiyi.entity.DrugCompany::getCompanyId, com.huiyi.entity.DrugCompany::getCompanyName)
                .list());
    }

    @Operation(summary = "根据ID查询医药公司")
    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(drugCompanyService.getById(id));
    }

    @Operation(summary = "新增医药公司")
    @PostMapping
    public R<?> add(@RequestBody DrugCompany company) {
        drugCompanyService.save(company);
        return R.ok();
    }

    @Operation(summary = "修改医药公司信息")
    @PutMapping
    public R<?> update(@RequestBody DrugCompany company) {
        drugCompanyService.updateById(company);
        return R.ok();
    }

    @Operation(summary = "删除医药公司")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        drugCompanyService.removeById(id);
        return R.ok();
    }

    // ========== 政策管理 ==========

    @Operation(summary = "查询某公司的政策列表")
    @GetMapping("/policy/list/{companyId}")
    public R<?> policyList(@PathVariable Long companyId) {
        return R.ok(companyPolicyService.lambdaQuery()
                .eq(CompanyPolicy::getCompanyId, companyId).list());
    }

    @Operation(summary = "分页查询政策")
    @GetMapping("/policy/page")
    public R<?> policyPage(@RequestParam(defaultValue = "1") Integer current,
                           @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(companyPolicyService.page(new Page<>(current, size)));
    }

    @Operation(summary = "新增公司政策")
    @PostMapping("/policy")
    public R<?> addPolicy(@RequestBody CompanyPolicy policy) {
        companyPolicyService.save(policy);
        return R.ok();
    }

    @Operation(summary = "修改公司政策")
    @PutMapping("/policy")
    public R<?> updatePolicy(@RequestBody CompanyPolicy policy) {
        companyPolicyService.updateById(policy);
        return R.ok();
    }

    @Operation(summary = "删除公司政策")
    @DeleteMapping("/policy/{id}")
    public R<?> deletePolicy(@PathVariable Long id) {
        companyPolicyService.removeById(id);
        return R.ok();
    }
}
