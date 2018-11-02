package com.gizwits.lease.packages.entity;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 包时套餐订单
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
@TableName("time_package_order")
public class TimePackageOrder extends Model<TimePackageOrder> {

    private static final long serialVersionUID = 1L;

    @TableId("order_no")
	private String orderNo;
    /**
     * 状态（参考订单状态）
     */
	private Integer status;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 套餐id
     */
	@TableField("package_id")
	private Integer packageId;
    /**
     * 包多少天
     */
	private Integer days;
    /**
     * 费用
     */
	private BigDecimal fee;
	/**
	 * 适用城市
	 */
	private String city;
    /**
     * 有效期
     */
	@TableField("valid_time")
	private Date validTime;
    /**
     * 支付类型
     */
	@TableField("pay_type")
	private Integer payType;
    /**
     * 支付时间
     */
	@TableField("pay_time")
	private Date payTime;
    /**
     * 上一张订单id（续费时）
     */
	@TableField("pre_order_no")
	private String preOrderNo;
    /**
     * 上一张订单有效期（续费时）
     */
	@TableField("pre_valid_time")
	private Date preValidTime;
	private Date ctime;
	private Date utime;
	@TableField("is_deleted")
	private Boolean isDeleted;


	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getPackageId() {
		return packageId;
	}

	public void setPackageId(Integer packageId) {
		this.packageId = packageId;
	}

	public Integer getDays() {
		return days;
	}

	public void setDays(Integer days) {
		this.days = days;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Date getValidTime() {
		return validTime;
	}

	public void setValidTime(Date validTime) {
		this.validTime = validTime;
	}

	public Integer getPayType() {
		return payType;
	}

	public void setPayType(Integer payType) {
		this.payType = payType;
	}

	public Date getPayTime() {
		return payTime;
	}

	public void setPayTime(Date payTime) {
		this.payTime = payTime;
	}

	public String getPreOrderNo() {
		return preOrderNo;
	}

	public void setPreOrderNo(String preOrderNo) {
		this.preOrderNo = preOrderNo;
	}

	public Date getPreValidTime() {
		return preValidTime;
	}

	public void setPreValidTime(Date preValidTime) {
		this.preValidTime = preValidTime;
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

	public Boolean isIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	protected Serializable pkVal() {
		return this.orderNo;
	}

}
