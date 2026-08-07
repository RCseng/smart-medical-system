-- =============================================
-- 慧医数字医疗应用系统 - 数据库初始化脚本
-- 注意：所有表均不设置外键约束
-- =============================================

CREATE DATABASE IF NOT EXISTS huiyi_medical DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE huiyi_medical;

-- 1. 用户信息表
DROP TABLE IF EXISTS account;
CREATE TABLE account (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键 id',
    uname       VARCHAR(255) DEFAULT NULL COMMENT '登录用户名',
    pwd         VARCHAR(255) DEFAULT NULL COMMENT '加密密码',
    realname    VARCHAR(255) DEFAULT NULL COMMENT '真实姓名',
    phonenumber VARCHAR(255) DEFAULT NULL COMMENT '手机号',
    utype       VARCHAR(11)  DEFAULT NULL COMMENT '角色：1 管理员，2 医生，3 患者',
    createtime  DATETIME(6)  DEFAULT NULL COMMENT '创建时间',
    updatetime  DATETIME(6)  DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 2. 省/市/县数据表
DROP TABLE IF EXISTS china;
CREATE TABLE china (
    id        INT         NOT NULL COMMENT '区域主键 id',
    name      VARCHAR(40) DEFAULT NULL COMMENT '省市县名称',
    parent_id INT         DEFAULT NULL COMMENT '上级区域 id',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='省市区数据表';

-- 3. 城市地点管理表
DROP TABLE IF EXISTS city;
CREATE TABLE city (
    city_id     BIGINT  NOT NULL AUTO_INCREMENT COMMENT '城市主键编号',
    city_name   VARCHAR(255) DEFAULT NULL COMMENT '城市名称',
    city_number INT     DEFAULT NULL COMMENT '城市编码数字',
    createtime  DATETIME DEFAULT NULL COMMENT '创建时间',
    updatetime  DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (city_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='城市地点管理表';

-- 4. 医药公司政策表
DROP TABLE IF EXISTS company_policy;
CREATE TABLE company_policy (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '政策主键 id',
    company_id  BIGINT       DEFAULT NULL COMMENT '关联药企 id',
    title       VARCHAR(255) DEFAULT NULL COMMENT '政策标题',
    message     TEXT         DEFAULT NULL COMMENT '政策详细内容',
    create_time DATETIME     DEFAULT NULL COMMENT '政策创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医药公司政策表';

-- 5. 医生信息表
DROP TABLE IF EXISTS doctor;
CREATE TABLE doctor (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '医师主键 id',
    account_id  BIGINT       DEFAULT NULL COMMENT '关联账号 id',
    hospital    VARCHAR(255) DEFAULT '青岛第一人民医院' COMMENT '所属医院',
    level_id    BIGINT       DEFAULT NULL COMMENT '关联医师级别 id',
    age         INT          DEFAULT NULL COMMENT '医师年龄',
    createtime  DATETIME(6)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生信息表';

-- 6. 医生级别表
DROP TABLE IF EXISTS doctor_level;
CREATE TABLE doctor_level (
    id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '级别主键 id',
    name VARCHAR(255) DEFAULT NULL COMMENT '职称名称（主任医师等）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生级别表';

-- 7. 药品信息表
DROP TABLE IF EXISTS drug;
CREATE TABLE drug (
    drug_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '药品主键 id',
    drug_name   VARCHAR(255) DEFAULT NULL COMMENT '药品名称',
    drug_effect TEXT         DEFAULT NULL COMMENT '药品功效主治',
    drug_info   TEXT         DEFAULT NULL COMMENT '药品成分、规格信息',
    drug_img    VARCHAR(255) DEFAULT NULL COMMENT '药品图片访问 URL',
    createtime  DATETIME(6)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (drug_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品信息表';

-- 8. 药品药店关系中间表
DROP TABLE IF EXISTS drug_sale;
CREATE TABLE drug_sale (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '中间表主键 id',
    drug_id BIGINT DEFAULT NULL COMMENT '关联药品 id',
    sale_id BIGINT DEFAULT NULL COMMENT '关联药店 id',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品药店关系中间表';

-- 9. 医药公司表
DROP TABLE IF EXISTS drugcompany;
CREATE TABLE drugcompany (
    company_id    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '药企主键 id',
    company_name  VARCHAR(255) DEFAULT NULL COMMENT '药企名称',
    company_phone VARCHAR(255) DEFAULT NULL COMMENT '药企联系电话',
    createtime    DATETIME     DEFAULT NULL COMMENT '创建时间',
    updatetime    DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医药公司表';

-- 10. 必备材料表
DROP TABLE IF EXISTS material;
CREATE TABLE material (
    id          INT          NOT NULL AUTO_INCREMENT COMMENT '耗材主键编号',
    title       VARCHAR(255) DEFAULT NULL COMMENT '耗材名称标题',
    message     TEXT         DEFAULT NULL COMMENT '耗材详细信息',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='必备材料表';

-- 11. 医保政策表
DROP TABLE IF EXISTS medical_policy;
CREATE TABLE medical_policy (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '医保政策主键 id',
    city_id     BIGINT       DEFAULT NULL COMMENT '关联城市 id',
    title       VARCHAR(255) DEFAULT NULL COMMENT '政策标题',
    message     TEXT         DEFAULT NULL COMMENT '政策简介、细则',
    create_time VARCHAR(255) DEFAULT NULL COMMENT '政策创建时间',
    update_time VARCHAR(255) DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医保政策表';

-- 12. 患者信息表
DROP TABLE IF EXISTS patient;
CREATE TABLE patient (
    id         INT          NOT NULL AUTO_INCREMENT COMMENT '患者主键 id',
    pname      VARCHAR(255) DEFAULT NULL COMMENT '患者姓名',
    age        INT          DEFAULT NULL COMMENT '患者年龄',
    sex        INT          DEFAULT NULL COMMENT '性别 1 男，2 女',
    state      INT          DEFAULT NULL COMMENT '就诊状态',
    enter_time DATETIME     DEFAULT NULL COMMENT '入院时间',
    out_time   DATETIME     DEFAULT NULL COMMENT '出院时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者信息表';

-- 13. 权限菜单表
DROP TABLE IF EXISTS premission;
CREATE TABLE premission (
    id    INT          NOT NULL AUTO_INCREMENT COMMENT '权限主键 id',
    name  VARCHAR(255) DEFAULT NULL COMMENT '菜单名称',
    title VARCHAR(255) DEFAULT NULL COMMENT '菜单展示标题',
    path  VARCHAR(255) DEFAULT NULL COMMENT '前端页面路由路径',
    pid   INT          DEFAULT NULL COMMENT '父菜单 id',
    level INT          DEFAULT NULL COMMENT '菜单层级',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限菜单表';

-- 14. 角色权限关系表
DROP TABLE IF EXISTS role_permission;
CREATE TABLE role_permission (
    id       INT         NOT NULL AUTO_INCREMENT COMMENT '关联主键 id',
    per_id   INT         DEFAULT NULL COMMENT '关联权限 id',
    roleName VARCHAR(11) DEFAULT NULL COMMENT '角色类型（1/2/3）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关系表';

-- 15. 药店信息表
DROP TABLE IF EXISTS sale;
CREATE TABLE sale (
    sale_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '药店主键 id',
    sale_name   VARCHAR(255) DEFAULT NULL COMMENT '药店名称',
    sale_phone  VARCHAR(255) DEFAULT NULL COMMENT '药店联系电话',
    longitude   DOUBLE       DEFAULT NULL COMMENT '经度',
    latitude    DOUBLE       DEFAULT NULL COMMENT '纬度',
    address     VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    createtime  DATETIME     DEFAULT NULL COMMENT '药店创建时间',
    updatetime  DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (sale_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药店信息表';

-- 16. 城市信息详情表
DROP TABLE IF EXISTS sysregion;
CREATE TABLE sysregion (
    id       INT          NOT NULL AUTO_INCREMENT COMMENT '区域主键 id',
    CityCode VARCHAR(20)  DEFAULT NULL COMMENT '城市编码',
    MerName  VARCHAR(100) DEFAULT NULL COMMENT '省市组合名称',
    Lat      FLOAT        DEFAULT NULL COMMENT '纬度',
    Lng      FLOAT        DEFAULT NULL COMMENT '经度',
    Level    INT          DEFAULT NULL COMMENT '区域层级（省/市/区县）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='城市信息详情表';

-- 17. 诊治类型表
DROP TABLE IF EXISTS treat_type;
CREATE TABLE treat_type (
    id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '诊治类型主键 id',
    name VARCHAR(255) DEFAULT NULL COMMENT '就诊类型名称（门诊、住院）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诊治类型表';

-- 18. 审计日志表
DROP TABLE IF EXISTS audit_log;
CREATE TABLE audit_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志主键 id',
    user_id     BIGINT       DEFAULT NULL COMMENT '操作用户 id',
    username    VARCHAR(255) DEFAULT NULL COMMENT '用户名',
    realname    VARCHAR(255) DEFAULT NULL COMMENT '真实姓名',
    module      VARCHAR(255) DEFAULT NULL COMMENT '操作模块',
    action      VARCHAR(50)  DEFAULT NULL COMMENT '操作类型（登录/退出/查询/新增/修改/删除）',
    description TEXT         DEFAULT NULL COMMENT '操作描述',
    target_id   VARCHAR(255) DEFAULT NULL COMMENT '目标数据 id',
    ip          VARCHAR(50)  DEFAULT NULL COMMENT '请求 IP',
    create_time DATETIME     DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    INDEX idx_module_action (module, action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- =============================================
-- 初始数据
-- =============================================

-- 默认管理员账号 (密码: admin123, MD5加密存储)
INSERT INTO account (uname, pwd, realname, utype, createtime) 
VALUES ('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', '1', NOW());

-- 医生级别初始数据
INSERT INTO doctor_level (name) VALUES 
('主任医师'), ('副主任医师'), ('主治医师'), ('住院医师'), ('实习医师');

-- 诊治类型初始数据
INSERT INTO treat_type (name) VALUES ('门诊'), ('住院');

-- 权限菜单初始数据
INSERT INTO premission (name, title, path, pid, level) VALUES 
('home', '主页数据面板', '/home', 0, 1),
('account', '用户管理', '/account', 0, 1),
('doctor', '医师管理', '/doctor', 0, 1),
('drugCompany', '医药公司管理', '/drugCompany', 0, 1),
('material', '必备材料管理', '/material', 0, 1),
('city', '城市信息管理', '/city', 0, 1),
('sale', '销售地点管理', '/sale', 0, 1),
('patient', '患者管理', '/patient', 0, 1),
('drug', '药品信息管理', '/drug', 0, 1),
('permission', '权限管理', '/permission', 0, 1),
('audit', '审计日志', '/audit', 0, 1),
('chat', '智能问答', '/chat', 0, 1),
('saleMap', '销售地点地图', '/saleMap', 0, 1);

-- 角色权限关系（角色1管理员拥有全部菜单）
INSERT INTO role_permission (per_id, roleName) VALUES 
(1, '1'), (2, '1'), (3, '1'), (4, '1'), (5, '1'), (6, '1'), (7, '1'), (8, '1'), (9, '1'), (10, '1'), (11, '1'), (12, '1'), (13, '1');
