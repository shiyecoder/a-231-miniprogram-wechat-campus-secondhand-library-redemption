package com.campus.book.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 全局时间格式化工具类 - 统一处理系统中所有的时间格式
 */
public class DateFormatUtil {

    /** 完整日期时间格式 */
    public static final String FULL_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /** 日期格式 */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /** 时间格式 */
    public static final String TIME_FORMAT = "HH:mm:ss";

    /** 年月格式 */
    public static final String MONTH_FORMAT = "yyyy-MM";

    /**
     * 格式化日期为完整日期时间字符串
     * @param date 日期对象
     * @return 格式化后的字符串，如 2026-01-05 09:00:00
     */
    public static String formatFull(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(FULL_FORMAT).format(date);
    }

    /**
     * 格式化日期为日期字符串
     * @param date 日期对象
     * @return 格式化后的字符串，如 2026-01-05
     */
    public static String formatDate(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(DATE_FORMAT).format(date);
    }

    /**
     * 格式化日期为年月字符串
     * @param date 日期对象
     * @return 格式化后的字符串，如 2026-01
     */
    public static String formatMonth(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(MONTH_FORMAT).format(date);
    }

    /**
     * 字符串解析为日期
     * @param dateStr 日期字符串
     * @param pattern 格式
     * @return 日期对象
     */
    public static Date parse(String dateStr, String pattern) {
        try {
            return new SimpleDateFormat(pattern).parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 生成订单号：ORD + 年月日时分秒 + 4位随机数
     */
    public static String generateOrderNo() {
        String dateStr = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int random = (int) (Math.random() * 9000) + 1000;
        return "ORD" + dateStr + random;
    }
}
