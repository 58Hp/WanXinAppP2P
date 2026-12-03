DROP DATABASE IF EXISTS `p2p_account`;

CREATE DATABASE `p2p_account` CHARACTER SET 'utf8' COLLATE 'utf8_general_ci';

Use p2p_account;

-- Create syntax for TABLE 'account'
CREATE TABLE `account`
(
    `ID`       bigint(20)  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `USERNAME` varchar(50)          DEFAULT NULL COMMENT '用户名',
    `MOBILE`   varchar(50)          DEFAULT NULL COMMENT '手机号',
    `PASSWORD` varchar(50)          DEFAULT NULL COMMENT '密码',
    `SALT`     varchar(50)          DEFAULT NULL COMMENT '加密盐',
    `STATUS`   tinyint(1)           DEFAULT NULL COMMENT '账号状态',
    `DOMAIN`   varchar(50) NOT NULL DEFAULT '',
    PRIMARY KEY (`ID`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8 COMMENT ='账号信息';


-- Create syntax for TABLE 'role'
CREATE TABLE `role`
(
    `ID`   bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `NAME` varchar(50) DEFAULT NULL COMMENT '角色名称',
    `CODE` varchar(50) DEFAULT NULL COMMENT '角色编码',
    PRIMARY KEY (`ID`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 3
  DEFAULT CHARSET = utf8 COMMENT ='角色信息';


-- Create syntax for TABLE 'account_role'
CREATE TABLE `account_role`
(
    `ID`         bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `ACCOUNT_ID` bigint(20) DEFAULT NULL COMMENT '账号标识',
    `ROLE_ID`    bigint(20) DEFAULT NULL COMMENT '角色标识',
    PRIMARY KEY (`ID`),
    KEY `Fk_Reference_15` (`ACCOUNT_ID`),
    KEY `FK-Reference_16` (`ROLE_ID`),
    CONSTRAINT `FK-Reference_16` FOREIGN KEY (`ROLE_ID`) REFERENCES `role` (`ID`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `Fk_Reference_15` FOREIGN KEY (`ACCOUNT_ID`) REFERENCES `account` (`ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  AUTO_INCREMENT = 3
  DEFAULT CHARSET = utf8 COMMENT ='账号-角色关系';

-- Create syntax for TABLE 'menu'
CREATE TABLE `menu`
(
    `ID`             bigint(20)  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `PARENT_ID`      bigint(20)   DEFAULT NULL COMMENT '父id',
    `TITLE`          varchar(50) NOT NULL COMMENT '菜单标题',
    `URL`            varchar(200) DEFAULT NULL COMMENT '链接url',
    `ICON`           varchar(50)  DEFAULT NULL COMMENT '图标',
    `SORT`           int(11)     NOT NULL COMMENT '排序',
    `COMMENT`        varchar(200) DEFAULT NULL COMMENT '说明',
    `STATUS`         int(11)     NOT NULL COMMENT '状态',
    `PRIVILEGE_CODE` varchar(50)  DEFAULT NULL COMMENT '绑定权限',
    PRIMARY KEY (`ID`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8 COMMENT ='菜单';

-- Create syntax for TABLE 'privilege'
CREATE TABLE `privilege`
(
    `ID`                 bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `NAME`               varchar(50) DEFAULT NULL COMMENT '权限名称',
    `CODE`               varchar(50) DEFAULT NULL COMMENT '权限编码',
    `PRIVILEGE_GROUP_ID` bigint(20)  DEFAULT NULL COMMENT '所属权限组id',
    PRIMARY KEY (`ID`),
    KEY `FK_Reference_6` (`PRIVILEGE_GROUP_ID`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8 COMMENT ='权限';

-- Create syntax for TABLE 'privilege_group'
CREATE TABLE `privilege_group`
(
    `ID`        bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `PARENT_ID` bigint(20)  DEFAULT NULL COMMENT '父id',
    `NAME`      varchar(50) DEFAULT NULL COMMENT '权限组名称',
    PRIMARY KEY (`ID`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8 COMMENT ='权限组';

-- Create syntax for TABLE 'role_privilege'
CREATE TABLE `role_privilege`
(
    `ID`           bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `ROLE_ID`      bigint(20) DEFAULT NULL COMMENT '角色id',
    `PRIVILEGE_ID` bigint(20) DEFAULT NULL COMMENT '权限id',
    PRIMARY KEY (`ID`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8 COMMENT ='角色-权限关系';

-- 注意此处0.3.0+ 增加唯一索引 ux_undo_log
CREATE TABLE `undo_log`
(
    `id`            bigint(20)   NOT NULL AUTO_INCREMENT,
    `branch_id`     bigint(20)   NOT NULL,
    `xid`           varchar(100) NOT NULL,
    `context`       varchar(128) NOT NULL,
    `rollback_info` longblob     NOT NULL,
    `log_status`    int(11)      NOT NULL,
    `log_created`   datetime     NOT NULL,
    `log_modified`  datetime     NOT NULL,
    `ext`           varchar(100) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8;