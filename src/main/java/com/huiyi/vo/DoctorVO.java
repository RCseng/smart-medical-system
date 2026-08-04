package com.huiyi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 医师信息视图（含账号信息与职称名称）
 */
@Data
public class DoctorVO {
    private Long id;
    private Long accountId;
    private String hospital;
    private Long levelId;
    private Integer age;
    private LocalDateTime createtime;
    private String uname;
    private String realname;
    private String levelName;
}
