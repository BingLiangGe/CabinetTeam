ALTER TABLE `product_command_config`
ADD COLUMN `is_clock_correct` INT(1) NOT NULL DEFAULT 0 COMMENT '是否需要时钟校准,0 否,1 是' ,
ADD COLUMN `calculate_value` INT(11) NULL COMMENT '换算数据点单位' ,
ADD COLUMN `error_range` INT(11) NULL COMMENT '误差范围',
ADD COLUMN `clock_correct_datapoint` VARCHAR(50) NULL COMMENT '时钟校准的数据点';
