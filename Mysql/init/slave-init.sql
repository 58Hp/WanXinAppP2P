-- 从库初始化脚本（仅在首次启动、数据目录为空时执行）
-- 先在从库本地建两个交易分片库（从库只同步这两个库，其他库不建）
CREATE DATABASE IF NOT EXISTS p2p_transaction_0 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS p2p_transaction_1 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 配置并启动主从复制（GTID 自动定位，无需手动指定 binlog 文件和位置）
CHANGE MASTER TO
  MASTER_HOST='mysql-master',
  MASTER_USER='repl',
  MASTER_PASSWORD='repl',
  MASTER_AUTO_POSITION=1;

START SLAVE;