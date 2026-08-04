package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.result.R;
import com.huiyi.entity.Drug;
import com.huiyi.service.DrugService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "药品信息管理")
@RestController
@RequestMapping("/drug")
public class DrugController {

    @Autowired
    private DrugService drugService;

    @Operation(summary = "分页查询药品")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Drug> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Drug::getDrugName, keyword)
                    .or().like(Drug::getDrugEffect, keyword));
        }
        wrapper.orderByDesc(Drug::getDrugId);
        return R.ok(drugService.page(new Page<>(current, size), wrapper));
    }

    @Operation(summary = "查询所有药品")
    @GetMapping("/list")
    public R<?> list() {
        return R.ok(drugService.list());
    }

    @Operation(summary = "根据ID查询药品")
    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(drugService.getById(id));
    }

    @Operation(summary = "新增药品")
    @PostMapping
    public R<?> add(@RequestBody Drug drug) {
        drugService.save(drug);
        return R.ok();
    }

    @Operation(summary = "修改药品信息")
    @PutMapping
    public R<?> update(@RequestBody Drug drug) {
        drugService.updateById(drug);
        return R.ok();
    }

    @Operation(summary = "删除药品")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        drugService.removeById(id);
        return R.ok();
    }
}
