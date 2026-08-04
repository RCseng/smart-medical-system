package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("treat_type")
public class TreatType {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
}
