package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("patient")
public class Patient {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String pname;
    private Integer age;
    private Integer sex;
    private Integer state;
    private LocalDateTime enterTime;
    private LocalDateTime outTime;
}
