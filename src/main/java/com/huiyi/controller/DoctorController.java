package com.huiyi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.common.result.R;
import com.huiyi.entity.Doctor;
import com.huiyi.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "医师管理")
@RestController
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @Operation(summary = "分页查询医师")
    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(doctorService.page(new Page<>(current, size)));
    }

    @Operation(summary = "根据ID查询医师")
    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(doctorService.getById(id));
    }

    @Operation(summary = "新增医师")
    @PostMapping
    public R<?> add(@RequestBody Doctor doctor) {
        doctorService.save(doctor);
        return R.ok();
    }

    @Operation(summary = "修改医师信息")
    @PutMapping
    public R<?> update(@RequestBody Doctor doctor) {
        doctorService.updateById(doctor);
        return R.ok();
    }

    @Operation(summary = "删除医师")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        doctorService.removeById(id);
        return R.ok();
    }
}
