package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("premission")
public class Premission {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String title;
    private String path;
    private Integer pid;
    private Integer level;
}
