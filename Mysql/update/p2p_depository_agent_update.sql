create procedure add_col() BEGIN

    IF NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'depository_record' AND COLUMN_NAME = 'RESPONSE_DATA' AND TABLE_SCHEMA = 'p2p_depository_agent')
    THEN
        ALTER TABLE `p2p_depository_agent`.`depository_record` ADD COLUMN `RESPONSE_DATA` text NULL COMMENT '处理结果' AFTER `CONFIRM_DATE`;
    END IF;

END;
CALL add_col();
drop procedure if exists add_col;
