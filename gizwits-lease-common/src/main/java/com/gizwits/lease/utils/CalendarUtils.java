package com.gizwits.lease.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class CalendarUtils {

	public static Calendar getZeroHourOfToday() {
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		return c;
	}

	public static Calendar getZeroHourOfYesterday() {
		Calendar c = getZeroHourOfToday();
		c.add(Calendar.DAY_OF_YEAR, -1);
		return c;
	}

	public static Calendar getZeroHourBeforeYesterday() {
		Calendar c = getZeroHourOfToday();
		c.add(Calendar.DAY_OF_YEAR, -2);
		return c;
	}

	public static Calendar getFirstDayOfThisMonth() {
		Calendar c = getZeroHourOfToday();
		c.set(Calendar.DAY_OF_MONTH, 1);
		return c;
	}

    /**
     * 获取前一天时间
     *
     * @return
     */
    public static Date getYesterday() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);
        return calendar.getTime();
    }

    /**
     * 给时间加上几个小时
     *
     * @param date   当前时间   Date
     * @param minute 需要加的时间 分钟
     * @return
     */
    public static Date addDateMinut(Date date, int minute) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (date == null)
            return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MINUTE, minute);// 24小时制
        date = cal.getTime();
        return date;
    }

}
