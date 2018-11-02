package com.gizwits.lease.test;

import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.stat.service.StatUserLocationService;
import com.gizwits.lease.stat.service.StatUserTrendService;
import com.gizwits.lease.stat.service.StatUserWidgetService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.work.service.WorkOrderService;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

/**
 * Description:
 * User: yinhui
 * Date: 2018-02-28
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@Transactional
public class WorkOrderAndUserTests {

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private UserService userService;

    @Autowired
    private StatUserTrendService statUserTrendService;

    @Autowired
    private StatUserLocationService statUserLocationService;

    @Autowired
    private StatUserWidgetService statUserWidgetService;


    @Test
    @Commit
    public void makeData() throws Exception {
        String start = "2018-02-1 00:00:00";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date begin = null;
        try {
            begin = sdf2.parse(start);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Date now = new Date();
        String nowTime = sdf.format(now);
        Random random = new Random();
        while (!start.equals(nowTime)) {
            System.out.println("========================>>>>>>>>>开始生成数据 time = " + begin);
            int num = random.nextInt(50) + 10;
            for (int i = 0; i < num; i++) {
                //生成工单数据
                workOrderService.insertWorkOrder(begin);
                //生成用户数据
                userService.insertWxUser(begin);
                userService.insertAppUser(begin);
            }

            begin = DateKit.addDate(begin, 1);


            //用户分布入库
//            statUserLocationService.setDataForLocation(begin);
            //用户看板
//            statUserWidgetService.setDataForWidget(begin);

//        }

            System.in.read();

        }
    }
}
