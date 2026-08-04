package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sale")
public class Sale {
    @TableId(value = "sale_id", type = IdType.AUTO)
    private Long saleId;
    private String saleName;
    private String salePhone;
    private LocalDateTime createtime;
    private LocalDateTime updatetime;
}
