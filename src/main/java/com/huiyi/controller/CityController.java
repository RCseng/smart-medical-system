package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.annotation.AuditLog;
import com.huiyi.common.result.R;
import com.huiyi.entity.City;
import com.huiyi.service.CityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "城市信息管理")
@RestController
@RequestMapping("/city")
public class CityController {

    @Autowired
    private CityService cityService;

    @Operation(summary = "分页查询城市")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<City> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(City::getCityName, keyword).or().like(City::getCityNumber, keyword));
        }
        wrapper.orderByDesc(City::getCityId);
        return R.ok(cityService.page(new Page<>(current, size), wrapper));
    }

    @Operation(summary = "查询所有城市(下拉列表)")
    @GetMapping("/list")
    public R<?> list() {
        return R.ok(cityService.list());
    }

    @AuditLog(module = "城市信息管理", action = "新增", description = "新增城市")
    @Operation(summary = "新增城市")
    @PostMapping
    public R<?> add(@RequestBody City city) {
        cityService.save(city);
        return R.ok();
    }

    @AuditLog(module = "城市信息管理", action = "修改", description = "修改城市")
    @Operation(summary = "修改城市")
    @PutMapping
    public R<?> update(@RequestBody City city) {
        cityService.updateById(city);
        return R.ok();
    }

    @AuditLog(module = "城市信息管理", action = "删除", description = "删除城市")
    @Operation(summary = "删除城市")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        cityService.removeById(id);
        return R.ok();
    }
}
