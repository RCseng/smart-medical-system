package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("audit_log")
public class AuditLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 操作用户ID（0=系统/匿名） */
    private Long userId;
    /** 用户名 */
    private String username;
    /** 真实姓名 */
    private String realname;
    /** 操作模块 */
    private String module;
    /** 操作类型：登录/退出/查询/新增/修改/删除 */
    private String action;
    /** 操作描述 */
    private String description;
    /** 目标数据ID */
    private String targetId;
    /** 请求IP */
    private String ip;
    /** 操作时间 */
    private LocalDateTime createTime;
}
