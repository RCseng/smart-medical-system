package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("drugcompany")
public class DrugCompany {
    @TableId(value = "company_id", type = IdType.AUTO)
    private Long companyId;
    private String companyName;
    private String companyPhone;
    private LocalDateTime createtime;
    private LocalDateTime updatetime;
}
