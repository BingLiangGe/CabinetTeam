package com.gizwits.boot.gen;

import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.utils.TimeUtils;
import org.junit.Test;
import org.omg.Messaging.SYNC_WITH_TRANSPORT;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Created by GaGi on 2017/7/19.
 */
public class BasicTest {
    @Test
    public void test() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DATE, 1);
        Date firstDay = c.getTime();
        System.out.print(firstDay);
    }

    @Test
    public void test1() {
//        OrderStatusMap map = new OrderStatusMap();
//        System.out.println(map);
//        IdGenerator.generateTradeNo()
    }


    @Test
    public void cusTime() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        //TODO 设置单位计算使用有效期
        //c.add(Calendar.DATE, 31);
        c.add(Calendar.MONTH, 0);

        String preDate = "2018-11-01 23:40:00";
        String toDate = "2018-11-04 4:20:00";
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat ctime23Format = new SimpleDateFormat("yyyy-MM-dd 23:00:00");
        SimpleDateFormat todayFormat = new SimpleDateFormat("yyyy-MM-dd");
        // 23:00 - 次日 06:00

        /**
         * 1、判断结束时间，跟创建时间，是否是同一天
         * 2、判断结束时间，是否在闲时时间，
         * 3、在闲时时间里，判断结束时间，是否
         */
        try {

            int dif = 0;
            Date ctime = new Date(format.parse(preDate).getTime());
            Date endtime = new Date(format.parse(toDate).getTime());
            Date ctime23 = null;
            Date mortime = null;
            //空闲时间
            long leisure = 0;

            //当前时间
            Calendar stat = Calendar.getInstance();

            System.out.println("订单创建：" + format.format(ctime));//订单创建时间
            System.out.println("订单结束：" + format.format(endtime));//订单结束时间

            stat.setTime(ctime);//订单当天23点

            if (stat.get(Calendar.HOUR_OF_DAY) < 5) {
                stat.add(Calendar.DATE, -1);
            }
            stat.set(Calendar.HOUR_OF_DAY, 0);
            stat.set(Calendar.MINUTE, 0);
            stat.set(Calendar.SECOND, 0);
            stat.set(Calendar.MILLISECOND, 0);
            stat.add(Calendar.HOUR_OF_DAY, 23);
            ctime23 = stat.getTime();
            System.out.println("当天23点：" + format.format(ctime23));

            stat.add(Calendar.HOUR_OF_DAY, 6);
            mortime = stat.getTime();
            System.out.println("次日结束5点：" + format.format(mortime));

            dif = TimeUtils.dayDiff(ctime, endtime);//计算订单创建到结束 间隔多少天
            System.out.println("相差：" + dif + " 时间：" + ((endtime.getTime() - ctime.getTime()) / 1000 / 60) + "分钟");

            System.out.println("判断是否在订单当天23点之后：" + (ctime23.before(endtime)));
            //判断订单结束时间是否在订单当天23点之后
            if (ctime23.before(endtime)) {
                //计算结束时间
                for (int i = 0; i < dif; i++) {
                    //如果为真，则在闲时时间
                    System.out.println("判断是否在次日结束5点之后：" + (mortime.before(endtime)));
                    if (mortime.before(endtime)) {
                        //计算闲时时间长 + 6
                        if (ctime23.before(ctime)) {
                            System.out.println("创建时间是否在闲时内：" + format.format(ctime));
                            leisure = leisure + mortime.getTime() - ctime.getTime();
                        } else {
                            leisure = leisure + mortime.getTime() - ctime23.getTime();
                        }
                        System.out.println("闲时时间1：" + leisure / 1000 / 60 + "分钟");
                        //判断订单是否在次日23点之后
                        stat.setTime(ctime23);
                        stat.add(Calendar.DATE, 1);
                        ctime23 = stat.getTime();
                        System.out.println("下个23点：" + format.format(ctime23));
                        System.out.println("判断是否在下个23点之后：" + (ctime23.before(endtime)));
                        if (ctime23.before(endtime)) {
                            //计算结束时间
                            stat.setTime(mortime);
                            stat.add(Calendar.DATE, 1);
                            mortime = stat.getTime();
                            System.out.println("下个结束5点：" + format.format(mortime));

                        } else {
                            System.out.println("判断是否在" + format.format(mortime.getTime()) + " 之前：" + (mortime.after(endtime)));
                            if (mortime.after(endtime)) {
                                leisure = leisure + endtime.getTime() - mortime.getTime();
                                System.out.println("闲时时间3：" + leisure / 1000 / 60 + "分钟");
                            }
                            System.out.println("终止循环：");
                            break;
                        }
                    } else {
                        //计算闲时时间
                        System.out.println((endtime.getTime() - ctime23.getTime()) / 1000 / 60);
                        leisure = leisure + endtime.getTime() - ctime23.getTime();
                        System.out.println("闲时时间2：" + leisure / 1000 / 60 + "分钟");
                    }
                }
            } else {
                //否则结束时间不在闲时，闲时为0

            }

            Double houtstime = Double.valueOf(leisure / 1000 / 60);
            System.out.println("计算实际闲时分钟：" + houtstime);
        } catch (ParseException p) {
            p.printStackTrace();
        }
    }


    @Test
    public void testJson() {
        String preDate = "2018-11-22 19:30:34";
        String toDate = "2018-11-23 14:27:00";
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat ctime23Format = new SimpleDateFormat("yyyy-MM-dd 23:00:00");
        SimpleDateFormat todayFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            int dif = 0;
            Date ctime = new Date(format.parse(preDate).getTime());
            Date endtime = new Date(format.parse(toDate).getTime());
            Date ctime5 = null;
            Date ctime23 = null;
            Date ctime24 = null;
            Date end5 = null;
            Date end23 = null;
            Date end0 = null;
            //空闲时间
            double leisure = 0;

            dif = TimeUtils.dayDiffX(ctime, endtime);//计算订单创建到结束 间隔多少天
            System.out.println("相差：" + dif + " 时间：" + ((endtime.getTime() - ctime.getTime()) / 1000 / 60) + "分钟");

            Calendar statX = Calendar.getInstance();
            statX.setTime(ctime);
            statX.set(Calendar.HOUR_OF_DAY, 0);
            statX.set(Calendar.MINUTE, 0);
            statX.set(Calendar.SECOND, 0);
            statX.set(Calendar.MILLISECOND, 0);
            statX.add(Calendar.HOUR_OF_DAY, 5);
            ctime5 = statX.getTime();
            System.out.println("创建订单5点的时间:" + format.format(ctime5));
            statX.set(Calendar.HOUR_OF_DAY, 0);
            statX.add(Calendar.HOUR_OF_DAY, 23);
            ctime23 = statX.getTime();
            System.out.println("创建订单23点的时间:" + format.format(ctime23));
            statX.set(Calendar.HOUR_OF_DAY, 0);
            statX.add(Calendar.HOUR_OF_DAY, 24);
            ctime24 = statX.getTime();
            System.out.println("创建订单24点的时间:" + format.format(ctime24));

            statX.setTime(endtime);
            statX.set(Calendar.HOUR_OF_DAY, 0);
            statX.set(Calendar.MINUTE, 0);
            statX.set(Calendar.SECOND, 0);
            statX.set(Calendar.MILLISECOND, 0);
            statX.set(Calendar.HOUR_OF_DAY, 5);
            end5 = statX.getTime();
            System.out.println("结束订单5点的时间:" + format.format(end5));
            statX.set(Calendar.HOUR_OF_DAY, 0);
            statX.add(Calendar.HOUR_OF_DAY, 23);
            end23 = statX.getTime();
            System.out.println("结束订单23点的时间:" + format.format(end23));
            statX.set(Calendar.HOUR_OF_DAY, 0);
//            statX.add(Calendar.HOUR_OF_DAY,24);
            end0 = statX.getTime();
            System.out.println("结束订单0点的时间:" + format.format(end0));

            //如果算出的时间小于1，则计算开始和结束时间 //如果开始和结束时间大于1，则加 x * 360   x天的闲时时间
            //中间间隔时间
            double middle = 0;
            if (dif >= 1) {
                middle = dif * 60 * 6;
            }
            double sTime = 0;
            //判断开始时间当天闲时
            if (ctime.getTime() <= ctime5.getTime()) { //5点前   5   23点有一小时闲时
                sTime = (ctime5.getTime() - ctime.getTime() + ctime24.getTime() - ctime23.getTime()) / 1000 / 60;
            } else if (ctime.getTime() <= ctime23.getTime()) { //23点前
                sTime = (ctime24.getTime() - ctime23.getTime()) / 1000 / 60;
            } else { //24点前
                sTime = (ctime24.getTime() - ctime.getTime()) / 1000 / 60;
            }
            //判断结束时间当天闲时
            double eTime = 0;
            if (endtime.getTime() <= end23.getTime()) {//5点前
                eTime = (end5.getTime() - end0.getTime()) / 1000 / 60;
            } else {
                eTime = (endtime.getTime() - end23.getTime() + end5.getTime() - end0.getTime()) / 1000 / 60;
            }
            leisure = middle + sTime + eTime;
            System.out.println("闲时时长为 ------：" + leisure);

        } catch (ParseException p) {
            p.printStackTrace();
        }
    }
}
