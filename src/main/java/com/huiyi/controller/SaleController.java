package com.huiyi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.annotation.AuditLog;
import com.huiyi.common.result.R;
import com.huiyi.entity.Sale;
import com.huiyi.mapper.SaleMapper;
import com.huiyi.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

@Tag(name = "销售地点管理")
@RestController
@RequestMapping("/sale")
public class SaleController {

    @Autowired
    private SaleService saleService;
    @Autowired
    private SaleMapper saleMapper;

    @Operation(summary = "销售地点月度新增趋势")
    @GetMapping("/trend")
    public R<?> trend() {
        return R.ok(saleMapper.selectMonthTrend());
    }

    @Operation(summary = "分页查询销售地点")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Sale> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Sale::getSaleName, keyword).or().like(Sale::getSalePhone, keyword));
        }
        wrapper.orderByDesc(Sale::getSaleId);
        return R.ok(saleService.page(new Page<>(current, size), wrapper));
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

    @AuditLog(module = "销售地点管理", action = "新增", description = "新增销售地点")
    @Operation(summary = "新增销售地点")
    @PostMapping
    @CacheEvict(value = "home:stats", allEntries = true)
    public R<?> add(@RequestBody Sale sale) {
        saleService.save(sale);
        return R.ok();
    }

    @AuditLog(module = "销售地点管理", action = "修改", description = "修改销售地点")
    @Operation(summary = "修改销售地点")
    @PutMapping
    @CacheEvict(value = "home:stats", allEntries = true)
    public R<?> update(@RequestBody Sale sale) {
        saleService.updateById(sale);
        return R.ok();
    }

    @AuditLog(module = "销售地点管理", action = "删除", description = "删除销售地点")
    @Operation(summary = "删除销售地点")
    @DeleteMapping("/{id}")
    @CacheEvict(value = "home:stats", allEntries = true)
    public R<?> delete(@PathVariable Long id) {
        saleService.removeById(id);
        return R.ok();
    }
}
