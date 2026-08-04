package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("city")
public class City {
    @TableId(type = IdType.AUTO)
    private Long cityId;
    private String cityName;
    private Integer cityNumber;
    private LocalDateTime createtime;
    private LocalDateTime updatetime;
}
