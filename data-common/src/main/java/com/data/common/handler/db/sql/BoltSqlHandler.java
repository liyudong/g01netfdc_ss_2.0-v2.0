package com.data.common.handler.db.sql;

import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * sql常量
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/20 8:14
 **/
@Component
public class BoltSqlHandler {

    /**
     * 螺栓表是否存在
     *
     * @param fanName
     * @return java.lang.String
     *
     * @author guoyuankun
     * @date 2022/10/18 9:15
     **/
    public static String existTableSql(String fanName) {
        fanName = fanName.replaceAll("\\[|\\]","");
        // String sql = "SELECT * FROM sys.all_objects WHERE object_id = OBJECT_ID(N'[dbo].[%s]') AND type IN ('U')";
        String sql = "SELECT name  FROM syscolumns  WHERE id = object_id( N'[dbo].[%s]' )";

        return String.format(sql, fanName);
    }

    /**
     * 查询最新数据（1条）
     *
     * @param fanName 风机名称
     * @return java.lang.String
     *
     * @author guoyuankun
     * @date 2022/9/20 8:35
     **/
    public static String queryLastOne(String columsASstr, String fanName) {
        String sql = "select top 1 时间 AS 'time' "
                + "%s"
                + " From dbo.%s order by 1 desc";
        return String.format(sql, columsASstr, fanName);
    }

    /**
     * 按时间范围查询(限制最多1000条数据)
     *
     * @param fanName   风机名称
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return java.lang.String
     *
     * @author guoyuankun
     * @date 2022/9/20 8:34
     **/
    public static String queryByTime(String columsASstr,String fanName, String startTime, String endTime) {
        String sql = "SELECT"
                + "  时间 as 'time'"
                + "%s"
                + " from dbo.%s WHERE 时间 >= '%s' and 时间 <= '%s' ORDER BY 1 asc";
        return String.format(sql,columsASstr, fanName, startTime, endTime);
    }


    /**
     * 查询通道状态（是否掉线：24小时之内没有变化）
     * 0：掉线，非0：正常
     *
     * @param fanName 风机名称
     * @return java.lang.String
     *
     * @author guoyuankun
     * @date 2022/9/21 8:57
     **/
    public static String queryStateByTime(String columsASstr, String fanName) {
        Date now = new Date();
        String startTime = DateFormatUtils.format(DateUtils.addDays(now, -1), "yyyy/MM/dd HH:mm:ss");
        String endTime = DateFormatUtils.format(now, "yyyy/MM/dd HH:mm:ss");
        String sql = "SELECT "
                + "  MAX(时间) time"
                + "%s"
                + " FROM dbo.%s "
                + " WHERE "
                + " 时间 >= '%s'"
                + " AND"
                + " 时间 <= '%s'";
        return String.format(sql, columsASstr, fanName, startTime, endTime);
    }

}
