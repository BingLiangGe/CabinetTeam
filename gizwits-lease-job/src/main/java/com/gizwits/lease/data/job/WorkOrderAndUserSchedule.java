package com.gizwits.lease.data.job;

import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.config.CronConfig;
import com.gizwits.lease.stat.service.StatUserLocationService;
import com.gizwits.lease.stat.service.StatUserTrendService;
import com.gizwits.lease.stat.service.StatUserWidgetService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.work.service.WorkOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;

/**
 * Description:
 * User: yinhui
 * Date: 2018-02-28
 */
@Component
public class WorkOrderAndUserSchedule {

    private static Logger logger = LoggerFactory.getLogger(WorkOrderAndUserSchedule.class);
    @Autowired
    private CronConfig cronConfig;

    @Autowired
    private UserService userService;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private StatUserTrendService statUserTrendService;

    @Autowired
    private StatUserLocationService statUserLocationService;

    @Autowired
    private StatUserWidgetService statUserWidgetService;

    // @Scheduled(cron = "#{cronConfig.getEveryTenMin()}")
    public void makeData() {
        logger.info("数据开始生成时间 ：" + DateKit.getTimestampString(new Date()));
        //随机生成
        Date date = new Date();
        Random random = new Random();
        int user = random.nextInt(10) + 1;
        int workOrder = random.nextInt(5) + 1;
        for (int i = 0; i < user; i++) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.HOUR_OF_DAY, -1);
            calendar.set(Calendar.MINUTE, random.nextInt(60));
            date = calendar.getTime();
            if (i % 5 == 1 || i % 5 == 3) {
                userService.insertAppUser(date);
            } else {
                userService.insertWxUser(date);
            }
            if (i <= workOrder) {
                workOrderService.insertWorkOrder(date);
            }
        }
        logger.info("数据生成结束时间 ：" + DateKit.getTimestampString(new Date()));
    }

}
