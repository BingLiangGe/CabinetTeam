package com.gizwits.lease.test;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.demo.service.OrderDemoService;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.entity.OrderDataFlow;
import com.gizwits.lease.stat.dto.StatOrderAnalysisDto;
import com.gizwits.lease.stat.entity.StatDeviceLocation;
import com.gizwits.lease.stat.entity.StatDeviceOrderWidget;
import com.gizwits.lease.stat.entity.StatDeviceTrend;
import com.gizwits.lease.stat.entity.StatOrder;
import com.gizwits.lease.stat.service.StatDeviceLocationService;
import com.gizwits.lease.stat.service.StatDeviceOrderWidgetService;
import com.gizwits.lease.stat.service.StatDeviceTrendService;
import com.gizwits.lease.stat.service.StatOrderService;
import com.gizwits.lease.util.DateUtil;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.commons.lang.time.DateUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

@SpringBootTest
@RunWith(SpringRunner.class)
//@Transactional
public class StatTests {

    private static final Logger logger = LoggerFactory.getLogger(StatTests.class);

    @Autowired
    private StatDeviceOrderWidgetService statDeviceOrderWidgetService;

    @Autowired
    private StatOrderService statOrderService;

    @Autowired
    private StatDeviceTrendService statDeviceTrendService;

    @Autowired
    private StatDeviceLocationService statDeviceLocationService;

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private OrderBaseDao orderBaseDao;

    @Test
    @Commit
    public void testHistoryStatDeviceOrderWidget() {
        Date now = new Date();

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.MONTH, Calendar.MARCH);
        calendar.set(Calendar.DAY_OF_MONTH, 5);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        Date startTime = calendar.getTime();

        Date today = startTime;
        while (today.before(now)) {
            setDataForStatDeviceOrderWidget(today);
            today = DateUtils.addDays(today, 1);
        }

        logger.info("stat_device_order_widget finish use {} mins", (new Date().getTime() - now.getTime()) / 1000 / 60);
    }

    private void setDataForStatDeviceOrderWidget(Date statDate) {

        // 清除统计数据 重新统计
        Wrapper<StatDeviceOrderWidget> wrapper = new EntityWrapper<>();
        wrapper.eq("DATE(ctime)", DateFormatUtils.format(statDate, "yyyy-MM-dd"));
        statDeviceOrderWidgetService.delete(wrapper);

        //设置日期
        Date now = statDate;
        Date today = DateUtil.getDayStartTime(now);
        Date yesterday = DateUtil.addDay(today, -1);
        Date beforeYesterday = DateUtil.addDay(today, -2);
        Date tomorrow = DateUtil.addDay(today, 1);
        Date firstDay = DateUtil.setField(today, Calendar.DAY_OF_MONTH, 1);
        //先查询设备中存在的ownerId
        List<Integer> idList = deviceDao.getDiffOwnerId();
        for (Integer ownerId : idList) {
            try {
                statDeviceOrderWidgetService.setDataForWidgetByOwnerId(firstDay, now, yesterday, beforeYesterday, today, tomorrow, ownerId);
            } catch (Exception e) {
                logger.error("ownerId " + ownerId + " stat_device_order_widget fail", e);
            }
        }
    }

    @Test
    @Commit
    public void testStatOrder() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.MONTH, Calendar.MARCH);
        calendar.set(Calendar.DAY_OF_MONTH, 4);
        Date today = DateUtil.getDayStartTime(calendar.getTime());
        setDataForStatOrder(today);
        logger.info("test over!");
    }

    @Test
    @Commit
    public void testBatchStatOrder() {
        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.set(Calendar.MONTH, Calendar.FEBRUARY);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        Date startDate = calendar.getTime();

        calendar.setTime(now);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        Date endDate = calendar.getTime();

        Date today = startDate;
        while (today.before(endDate)) {
            // 清除统计数据 重新统计
            Wrapper<StatOrder> wrapper = new EntityWrapper<>();
            wrapper.eq("DATE(ctime)", DateFormatUtils.format(today, "yyyy-MM-dd"));
            statOrderService.delete(wrapper);

            setDataForStatOrder(today); // 统计 today 的数据 today is stat_order.ctime
            today = DateUtils.addDays(today, 1);
        }
        logger.info("stat_order finish use {} mins", (new Date().getTime() - now.getTime()) / 1000 / 60);
    }

    public void setDataForStatOrder(Date date) {
        logger.info("===============订单统计开始" + DateKit.getTimestampString(date));
        //1.查询所有没有删除的设备
        List<Device> deviceList = deviceDao.selectList(new EntityWrapper<Device>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).setSqlSelect("sno, owner_id"));

        /*
        StatOrderAnalysisDto statOrderAnalysisDto = new StatOrderAnalysisDto();
        statOrderAnalysisDto.setDateFormat("%Y-%m-%d");
        statOrderAnalysisDto.setFromDate(date);
        statOrderAnalysisDto.setToDate(date);
        List<StatOrder> statOrderList = statOrderDao.getOrderAnalysisByIds(statOrderAnalysisDto, null);
        if (!statOrderList.isEmpty()) {
            logger.info("==================={}已统计过，不需要再次统计", DateKit.getTimestampString(date));
            return;
        }
        */

        Date beforeDate = DateKit.addDate(date, -1);
        /** 需求是统计所有订单
         //定义订单的状态为支付完成
         List<Integer> status = new ArrayList<>();
         status.add(2);
         */
        //2.根据每个设备的sno查询订单的总额和订单的数量
        for (Device device : deviceList) {
            setDataForStatOrderOnDevice(device, date, beforeDate);
        }
    }

    private void setDataForStatOrderOnDevice(Device device, Date statDate, Date statDateYesterday) {
        try {
            //添加到数据库
            // statOrderService.setDataForStatByDevice(device, statDate, statDateYesterday, null);
        } catch (Exception e) {
            logger.error("===================设备：" + device.getSno() + "导入到订单分析表失败,原因如下：", e);
            StatOrder statOrder = new StatOrder();
            //根据设备查询设备昨天的总金额与总数量
            Map<String, Number> map = orderBaseDao.findForStatOrder(device.getSno(), statDate,null);
            Integer orderCountYesterday = map.get("oCount").intValue();
            //根据设备的ownerId查询订单数
            Integer orderCountBeforeYesterday = orderBaseDao.findForStatOrder(device.getSno(), statDateYesterday,null)
                    .get("oCount").intValue();
            //将设备的device的ownerId设为统计表中的sysUserId
            statOrder.setSysUserId(device.getOwnerId());
            statOrder.setSno(device.getSno());
            statOrder.setCtime(statDate);
            //将统计表中的运营商id设为ownerId
            statOrder.setOperatorId(device.getOwnerId());
            statOrder.setOrderAmount(map.get("oAmount").doubleValue());
            statOrder.setOrderCount(orderCountYesterday);
            Double orderNewPercent = ParamUtil.isNullOrZero(orderCountBeforeYesterday)?0.0: (double)(orderCountYesterday-orderCountBeforeYesterday)/orderCountBeforeYesterday;
            // statOrder.setOrderedPercent(orderNewPercent*100);
            statOrderService.insertOrUpdate(statOrder);
        }
    }

    @Test
    public void testStatDeviceTrend() {
        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.set(Calendar.MONTH, Calendar.FEBRUARY);
        calendar.set(Calendar.DAY_OF_MONTH, 2); // 统计昨天的数据
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        Date startDate = calendar.getTime();

        Date today = startDate;
        while (today.before(now)) {
            Date yesterday = DateKit.addDate(today, -1); // this is stat_device_trend.ctime

            // 清除统计数据 重新统计
            Wrapper<StatDeviceTrend> wrapper = new EntityWrapper<>();
            wrapper.eq("DATE(ctime)", DateFormatUtils.format(yesterday, "yyyy-MM-dd"));
            statDeviceTrendService.delete(wrapper);

            //根据机智云平台获取产品id对应的设备活跃数
//            Map<Integer, Integer> mapProductIdAndCount = statDeviceTrendService.getActiveCountFromGizwits();
            //查询设备中存在的ownerId的List
            List<Integer> idList = deviceDao.getDiffOwnerId();
            //根据从产品id查询
            for (Integer ownerId : idList) {
                try {
                    // statDeviceTrendService.setDataForDeviceTrendForOwnerId(today, yesterday, null, ownerId);
                } catch (Exception e) {
                    logger.error("setDataForDeviceTrendForOwnerId fail", e);
                }
            }

            today = DateUtils.addDays(today, 1);
        }
    }

    @Test
    public void testStatDeviceLocation() {
        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.set(Calendar.MONTH, Calendar.MARCH);
        calendar.set(Calendar.DAY_OF_MONTH, 6); // 统计昨天的数据
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        Date startDate = calendar.getTime();

        List<Integer> idList = deviceDao.getDiffOwnerId();

        Date today = startDate;
        while (today.before(now)) {
            Date yesterday = DateKit.addDate(today, -1); // this is stat_device_trend.ctime

            // 清除统计数据 重新统计
            Wrapper<StatDeviceLocation> wrapper = new EntityWrapper<>();
            wrapper.eq("DATE(ctime)", DateFormatUtils.format(yesterday, "yyyy-MM-dd"));
            statDeviceLocationService.delete(wrapper);

            for (Integer ownerId : idList) {
                try {
                    statDeviceLocationService.setDataForLocationByOwnerId(yesterday, ownerId);
                } catch (Exception e) {
                    logger.error("setDataForLocationByOwnerId fail", e);
                }
            }

            today = DateUtils.addDays(today, 1);
        }
    }

}
