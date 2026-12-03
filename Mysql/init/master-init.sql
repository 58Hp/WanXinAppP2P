-- 主库初始化脚本（仅在首次启动、数据目录为空时执行）
-- 1. 创建主从复制账号（用 mysql_native_password，避免 caching_sha2_password 要求 SSL 导致复制连不上）
CREATE USER IF NOT EXISTS 'repl'@'%' IDENTIFIED WITH mysql_native_password BY 'repl';
GRANT REPLICATION SLAVE ON *.* TO 'repl'@'%';
FLUSH PRIVILEGES;

-- 2. 按业务模块初始化各数据库（SOURCE 引用 business 目录下的建表脚本）
SOURCE /init-sql/business/p2p_uaa_init.sql;
SOURCE /init-sql/business/p2p_account_init.sql;
SOURCE /init-sql/business/p2p_consumer_init.sql;
SOURCE /init-sql/business/p2p_transaction_0_init.sql;
SOURCE /init-sql/business/p2p_transaction_1_init.sql;
SOURCE /init-sql/business/p2p_repayment_init.sql;
SOURCE /init-sql/business/p2p_depository_agent_init.sql;
SOURCE /init-sql/business/p2p_file_init.sql;
SOURCE /init-sql/business/wanxindepository-init.sql;
