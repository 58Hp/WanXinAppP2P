use `p2p_repayment`;
ALTER TABLE `p2p_repayment`.`repayment_plan` ADD UNIQUE INDEX `plan_unique` (`CONSUMER_ID`, `PROJECT_ID`, `NUMBER_OF_PERIODS`);
