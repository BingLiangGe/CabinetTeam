package com.gizwits.lease.user.service;

import com.baomidou.mybatisplus.service.IService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.user.dao.MtUserDao;
import com.gizwits.lease.user.dao.UserChargeCardOrderDao;
import com.gizwits.lease.user.entity.MtUser;
import com.gizwits.lease.user.entity.MtUserLog;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCardOrder;

import java.util.Date;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/* syh 美团测试 */
public interface MtUserLogService extends IService<MtUserLog> {

    void InsertChargeLog(String openId);

    MtUser getMtUserByOpenidAndSno(String openid,String sno);

}
