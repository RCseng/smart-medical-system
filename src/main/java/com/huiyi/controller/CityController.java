package com.huiyi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
                     @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(cityService.page(new Page<>(current, size)));
    }

    @Operation(summary = "查询所有城市(下拉列表)")
    @GetMapping("/list")
    public R<?> list() {
        return R.ok(cityService.list());
    }

    @Operation(summary = "新增城市")
    @PostMapping
    public R<?> add(@RequestBody City city) {
        cityService.save(city);
        return R.ok();
    }

    @Operation(summary = "删除城市")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        cityService.removeById(id);
        return R.ok();
    }
}
