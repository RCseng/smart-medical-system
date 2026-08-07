package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.annotation.AuditLog;
import com.huiyi.common.result.R;
import com.huiyi.entity.Material;
import com.huiyi.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "必备材料管理")
@RestController
@RequestMapping("/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @Operation(summary = "分页查询必备材料")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Material::getTitle, keyword).or().like(Material::getMessage, keyword));
        }
        wrapper.orderByDesc(Material::getId);
        return R.ok(materialService.page(new Page<>(current, size), wrapper));
    }

    @Operation(summary = "根据ID查询材料")
    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Integer id) {
        return R.ok(materialService.getById(id));
    }

    @AuditLog(module = "必备材料管理", action = "新增", description = "新增必备材料")
    @Operation(summary = "新增必备材料")
    @PostMapping
    public R<?> add(@RequestBody Material material) {
        materialService.save(material);
        return R.ok();
    }

    @AuditLog(module = "必备材料管理", action = "修改", description = "修改必备材料")
    @Operation(summary = "修改必备材料")
    @PutMapping
    public R<?> update(@RequestBody Material material) {
        materialService.updateById(material);
        return R.ok();
    }

    @AuditLog(module = "必备材料管理", action = "删除", description = "删除必备材料")
    @Operation(summary = "删除必备材料")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Integer id) {
        materialService.removeById(id);
        return R.ok();
    }
}
