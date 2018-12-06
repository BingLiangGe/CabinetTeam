package com.gizwits.lease.boliwei;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class BoliweiStateRParam {

    //总电量，单位：kwh
    private BigDecimal energy;
    //可借用数量
    private Integer borrow_avail;
    //可还数量
    private Integer repay_avail;
    // 充电柜状态：
    // fault -> 故障,
    // disable -> 停用,
    // normal -> 正常
    private String status;
    //各柜门状态
    private List<Door> doors;

    @Data
    public static class Door {
        // 序号
        private Integer index;
        // 工作状态：
        // fault -> 故障,
        // normal -> 正常
        private String status;
        // 门锁状态:
        // open -> 门锁打开
        // close -> 门锁锁上
        private String d_locker;
        // 柜门内电池的sn
        // 若无电池，值为“null”
        private String sn;
        // 电池锁状态：
        // open -> 电池锁打开
        // close -> 电池锁锁上
        private String b_locker;
        // 电池电压, 单位：V
        private BigDecimal vol;
        // 电池容量, 单位：mAh
        private BigDecimal cap;
        // 电池剩余电量, 单位: %
        private BigDecimal energy_left;

        private Integer banstat;
    }

}
