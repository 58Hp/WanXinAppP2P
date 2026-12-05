create procedure add_col() BEGIN

    IF NOT EXISTS(SELECT COUNT(*) AS column_exists FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'project_0' AND COLUMN_NAME = 'IS_ASSIGNMENT' AND TABLE_SCHEMA = 'p2p_transaction_0')
    THEN
        ALTER TABLE `p2p_transaction_0`.`project_0` ADD COLUMN `REQUEST_NO` varchar(50) NULL COMMENT '发标请求流水号' AFTER `IS_ASSIGNMENT`;
    END IF;

    IF NOT EXISTS(SELECT COUNT(*) AS column_exists FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'project_1' AND COLUMN_NAME = 'IS_ASSIGNMENT' AND TABLE_SCHEMA = 'p2p_transaction_0')
    THEN
        ALTER TABLE `p2p_transaction_0`.`project_1` ADD COLUMN `REQUEST_NO` varchar(50) NULL COMMENT '发标请求流水号' AFTER `IS_ASSIGNMENT`;
    END IF;

    IF NOT EXISTS(SELECT COUNT(*) AS column_exists FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'project_0' AND COLUMN_NAME = 'IS_ASSIGNMENT' AND TABLE_SCHEMA = 'p2p_transaction_1')
    THEN
        ALTER TABLE `p2p_transaction_1`.`project_0` ADD COLUMN `REQUEST_NO` varchar(50) NULL COMMENT '发标请求流水号' AFTER `IS_ASSIGNMENT`;
    END IF;

    IF NOT EXISTS(SELECT COUNT(*) AS column_exists FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'project_1' AND COLUMN_NAME = 'IS_ASSIGNMENT' AND TABLE_SCHEMA = 'p2p_transaction_1')
    THEN
        ALTER TABLE `p2p_transaction_1`.`project_1` ADD COLUMN `REQUEST_NO` varchar(50) NULL COMMENT '发标请求流水号' AFTER `IS_ASSIGNMENT`;
    END IF;

END;

drop procedure if exists add_col;
