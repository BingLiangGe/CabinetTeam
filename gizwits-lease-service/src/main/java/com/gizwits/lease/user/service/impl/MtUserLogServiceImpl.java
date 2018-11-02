package com.gizwits.lease.user.service.impl;


import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.user.dao.MtUserDao;
import com.gizwits.lease.user.dao.MtUserLogDao;
import com.gizwits.lease.user.entity.MtUser;
import com.gizwits.lease.user.entity.MtUserLog;
import com.gizwits.lease.user.service.MtUserLogService;
import com.gizwits.lease.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/* syh 美团测试 */
@Service
public class MtUserLogServiceImpl extends ServiceImpl<MtUserLogDao, MtUserLog> implements MtUserLogService {

    private static final Logger logger = LoggerFactory.getLogger("MT_LOGGER");

    @Autowired
    private UserService userService;

    @Autowired
    private MtUserDao mtUserDao;


    @Override
    public void InsertChargeLog(String openId) {

        MtUserLog mtUserLog = new MtUserLog();
        Integer mtUid = userService.getUserByOpenid(openId).getId();
        mtUserLog.setMtUid(mtUid);
        mtUserLog.setCtime(new Date());
        mtUserLog.insert();
    }

    @Override
    public MtUser getMtUserByOpenidAndSno(String openId,String sno)
    {
        return mtUserDao.findByOpenidAndSno(openId,sno);
    }

}
