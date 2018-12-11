package com.gizwits.lease.boliwei;

import lombok.Data;

/**
 * @Author fuzball
 * @Description 充电柜查询指令返回数据
 * @Date 2018/11/16 16:28 
 * @Param
 * @return 
 **/
@Data
public class BoliweiCtrlChargeRCParam {

    public static final String RESULT_SUCCESS = "success";
    public static final String RESULT_FAILURE = "failure";
    public static final String CTRL_TYPE_CHARGE = "charge";        //充电指令
    public static final String CTRL_TYPE_FINISH = "finish";        //结束充电
    public static final String CTRL_TYPE_KEEPON = "keepon";    //继续充电
    public static final String CTRL_TYPE_OPEN = "open";            //开柜门

    //控制类型
    private String ctrl_type;
    //门编号
    private Integer idx;
    //门锁状态 1106-门锁打开中 1105-门锁打开成功 1107-门锁打开失败 1108 充电没有关门
    private Integer type;
    //充电类型
    private Integer tm;
}
