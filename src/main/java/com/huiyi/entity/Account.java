package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("account")
public class Account {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String uname;
    private String pwd;
    private String realname;
    private String phonenumber;
    private String utype;
    private LocalDateTime createtime;
    private LocalDateTime updatetime;
}
