package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("drug_sale")
public class DrugSale {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long drugId;
    private Long saleId;
}
