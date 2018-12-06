package com.gizwits.lease.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TimeUtils {
    private static Logger LOGGER = LoggerFactory.getLogger(TimeUtils.class);
    private static SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS");
    private static ThreadLocal<Long> currentTimeMillis = new ThreadLocal<Long>() {
        protected Long initialValue() {
            return 0L;
        }
    };

    public static void mark(String key) {
        long temp = System.currentTimeMillis();
        if (currentTimeMillis.get() > 0) {
            long sub = temp - currentTimeMillis.get();
            LOGGER.info("time : {} {} {}", Thread.currentThread().getId(), key, format.format(new Date()));
            LOGGER.info("time : {} {} cost : {} milliseconds", Thread.currentThread().getId(), key, sub);
        }
        currentTimeMillis.set(temp);
    }

    public static int dayDiff(Date before, Date current) {
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        /*天数差*/
        long from1 = before.getTime();
        long to1 = current.getTime();
        int days = (int) ((to1 - from1) / (1000 * 60 * 60 * 24));
        days = days + 1;
        return days;
    }

    //取日期时间相减，得间隔日期
    public static int dayDiffX(Date before, Date current) {
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        /*天数差*/
        Calendar stat = Calendar.getInstance();
        stat.setTime(before);
        int start = stat.get(Calendar.DATE);
        stat.setTime(current);
        int end = stat.get(Calendar.DATE);
        int days = end - start - 1;
        return days >= 1 ? days : 0;
    }


}
