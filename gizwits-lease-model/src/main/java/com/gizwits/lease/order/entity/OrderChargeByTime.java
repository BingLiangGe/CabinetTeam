package com.gizwits.lease.order.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 订单扩展表(按时)
 * </p>
 *
 * @author fuzball
 * @since 2018-12-25
 */
@TableName("order_charge_by_time")
public class OrderChargeByTime extends Model<OrderChargeByTime> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键,与订单保持一致
     */
    @TableId("order_no")
	private String orderNo;
	private String sno;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 用户下发时长(0-储物,31-充满,1-24：时长，时长单位：30分钟) 
     */
	private Integer tm;
    /**
     * 电池类型(暂无定义，默认传0)
     */
	private Integer btype;
    /**
     * 柜子编号
     */
	private Integer idx;
    /**
     * 服务开始时间
     */
	@TableField("start_time")
	private Date startTime;
    /**
     * 服务结束时间
     */
	@TableField("end_time")
	private Date endTime;
    /**
     * 实际充电时长(分钟)
     */
	@TableField("tm_charge")
	private Integer tmCharge;
    /**
     * 实际储物时长(分钟)
     */
	@TableField("tm_storage")
	private Integer tmStorage;
    /**
     * 闲时时长(小时)
     */
	@TableField("tm_storage_free")
	private Double tmStorageFree;
    /**
     * 储物单价(元/小时)
     */
	@TableField("price_storage")
	private Double priceStorage;
    /**
     * 充电单价(元/小时)
     */
	@TableField("price_charge")
	private Double priceCharge;
    /**
     * 单位,分钟
     */
	private String unit;
    /**
     * 充电累计金额,元
     */
    @TableField("amount_charge")
    private Double amountCharge;
    /**
     * 储物累计金额,元
     */
	@TableField("amount_storage")
	private Double amountStorage;
    /**
     * 闲时储物费(元)
     */
    @TableField("amount_free_time")
    private Double amountFreeTime;
    /**
     * 忙时累计金额(元)
     */
    @TableField("amount_busy_time")
    private Double amountBusyTime;
    /**
     * 是否继续租赁标志(0:否(默认) 1-继续租赁)(此功能暂未实现)
     */
	private Integer flag;
    /**
     * 充电结束时间
     */
	@TableField("charge_end_time")
	private Date chargeEndTime;
    /**
     * 免费储物开始时间
     */
	@TableField("free_storage_start_time")
	private Date freeStorageStartTime;
    /**
     * 免费储物结束时间
     */
	@TableField("free_storage_end_time")
	private Date freeStorageEndTime;
    /**
     * 闲时累计储物时长(分钟)
     */
	@TableField("free_storage_time")
	private Integer freeStorageTime;
    /**
     * 忙时累计储物时长(分钟)
     */
	@TableField("busy_storage_time")
	private Integer busyStorageTime;
    /**
     * 总额
     */
	@TableField("amount_total")
    private Double amountTotal;
    /**
     * 标识订单是否进入过支付页面，默认0，1，表示进入过支付
     */
	@TableField("is_pay")
	private Integer isPay;


	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getSno() {
		return sno;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public Integer getTm() {
		return tm;
	}

	public void setTm(Integer tm) {
		this.tm = tm;
	}

	public Integer getBtype() {
		return btype;
	}

	public void setBtype(Integer btype) {
		this.btype = btype;
	}

	public Integer getIdx() {
		return idx;
	}

	public void setIdx(Integer idx) {
		this.idx = idx;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public Integer getTmCharge() {
		return tmCharge;
	}

	public void setTmCharge(Integer tmCharge) {
		this.tmCharge = tmCharge;
	}

	public Integer getTmStorage() {
		return tmStorage;
	}

	public void setTmStorage(Integer tmStorage) {
		this.tmStorage = tmStorage;
	}

	public Double getTmStorageFree() {
		return tmStorageFree;
	}

	public void setTmStorageFree(Double tmStorageFree) {
		this.tmStorageFree = tmStorageFree;
	}

	public Double getPriceStorage() {
		return priceStorage;
	}

	public void setPriceStorage(Double priceStorage) {
		this.priceStorage = priceStorage;
	}

	public Double getPriceCharge() {
		return priceCharge;
	}

	public void setPriceCharge(Double priceCharge) {
		this.priceCharge = priceCharge;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public Double getAmountCharge() {
		return amountCharge;
	}

	public void setAmountCharge(Double amountCharge) {
		this.amountCharge = amountCharge;
	}

	public Double getAmountStorage() {
		return amountStorage;
	}

	public void setAmountStorage(Double amountStorage) {
		this.amountStorage = amountStorage;
	}

    public Double getAmountFreeTime() {
        return amountFreeTime;
    }

    public void setAmountFreeTime(Double amountFreeTime) {
        this.amountFreeTime = amountFreeTime;
    }

    public Double getAmountBusyTime() {
        return amountBusyTime;
    }

    public void setAmountBusyTime(Double amountBusyTime) {
        this.amountBusyTime = amountBusyTime;
	}

	public Integer getFlag() {
		return flag;
	}

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public Date getChargeEndTime() {
        return chargeEndTime;
    }

    public void setChargeEndTime(Date chargeEndTime) {
        this.chargeEndTime = chargeEndTime;
    }

    public Date getFreeStorageStartTime() {
        return freeStorageStartTime;
    }

    public void setFreeStorageStartTime(Date freeStorageStartTime) {
        this.freeStorageStartTime = freeStorageStartTime;
    }

    public Date getFreeStorageEndTime() {
        return freeStorageEndTime;
    }

    public void setFreeStorageEndTime(Date freeStorageEndTime) {
        this.freeStorageEndTime = freeStorageEndTime;
    }

    public Integer getFreeStorageTime() {
        return freeStorageTime;
    }

    public void setFreeStorageTime(Integer freeStorageTime) {
        this.freeStorageTime = freeStorageTime;
    }

    public Integer getBusyStorageTime() {
        return busyStorageTime;
    }

    public void setBusyStorageTime(Integer busyStorageTime) {
        this.busyStorageTime = busyStorageTime;
    }

    public Double getAmountTotal() {
        return amountTotal;
    }

    public void setAmountTotal(Double amountTotal) {
        this.amountTotal = amountTotal;
    }

    public Integer getIsPay() {
        return isPay;
    }

    public void setIsPay(Integer isPay) {
        this.isPay = isPay;
    }

	@Override
	protected Serializable pkVal() {
		return this.orderNo;
	}

}
