package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("drug")
public class Drug {
    @TableId(value = "drug_id", type = IdType.AUTO)
    private Long drugId;
    private String drugName;
    private String drugEffect;
    private String drugInfo;
    private String drugImg;
    private LocalDateTime createtime;
}
