package com.huiyi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.result.R;
import com.huiyi.entity.Sale;
import com.huiyi.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "销售地点管理")
@RestController
@RequestMapping("/sale")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @Operation(summary = "分页查询销售地点")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(saleService.page(new Page<>(current, size)));
    }

    @Operation(summary = "查询所有销售地点(地图用)")
    @GetMapping("/list")
    public R<?> list() {
        return R.ok(saleService.list());
    }

    @Operation(summary = "根据ID查询销售地点")
    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(saleService.getById(id));
    }

    @Operation(summary = "新增销售地点")
    @PostMapping
    public R<?> add(@RequestBody Sale sale) {
        saleService.save(sale);
        return R.ok();
    }

    @Operation(summary = "修改销售地点")
    @PutMapping
    public R<?> update(@RequestBody Sale sale) {
        saleService.updateById(sale);
        return R.ok();
    }

    @Operation(summary = "删除销售地点")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        saleService.removeById(id);
        return R.ok();
    }
}
