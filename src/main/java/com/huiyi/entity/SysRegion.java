package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sysregion")
public class SysRegion {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String cityCode;
    private String merName;
    private Float lat;
    private Float lng;
    private Integer level;
}
