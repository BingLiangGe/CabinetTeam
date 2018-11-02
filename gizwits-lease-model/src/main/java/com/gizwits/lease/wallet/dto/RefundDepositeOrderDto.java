package com.gizwits.lease.wallet.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Description:退款押金单申请
 * User: yinhui
 * Date: 2018-04-24
 */
public class RefundDepositeOrderDto implements Serializable{

    /**
     * 验证码
     */
    @NotNull
    private String messageCode;
    /**
     * 用户id
     */
    @NotNull
    private Integer userId;
    /**
     * 手机号
     */
    @NotNull
    private String mobile;

    public String getMessageCode() {
        return messageCode;
    }

    public void setMessageCode(String messageCode) {
        this.messageCode = messageCode;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
