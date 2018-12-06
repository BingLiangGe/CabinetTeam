package com.gizwits.lease.report.entity;

/**
 * 封装赶回参数的实体
 */
public class EntityMap {

    /**
     * 设备序列号
     */
    private String sno;

    /**
     * 仓门序号
     */
    private Integer idx;

    /**
     * 对应仓的订单异常次数
     */
    private Integer counts;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getIdx() {
        return idx;
    }

    public void setIdx(Integer idx) {
        this.idx = idx;
    }

    public Integer getCounts() {
        return counts;
    }

    public void setCounts(Integer counts) {
        this.counts = counts;
    }
}
