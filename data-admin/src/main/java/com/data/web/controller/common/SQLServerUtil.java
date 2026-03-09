package com.data.web.controller.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作sqlserver数据库
 *
 * @author Liu Haochen
 * @date 2021/11/2 13:51
 */


@Component
public class SQLServerUtil {
    private static final Logger log = LoggerFactory.getLogger(SQLServerUtil.class);
    // 测试:Driver=SQL Server;server=192.168.0.10,1433\SQLEXPRESS;database=ZCDC;Uid=sa;Pwd=shiyan2020;
    // 龙羊峡：Driver=SQL Server;server=127.0.0.1,1433\SQLEXPRESS;database=LYXSDZDBQZDJC;Uid=sa;Pwd=zcdz@1234;
    // jdbc连接串
    // static String url = "jdbc:sqlserver://192.168.0.10:1433;DatabaseName=ZCDC;";
    // static String pass = "shiyan2020";


    @Value("${spring.datasource.druid.master.url}")
    private String urlValue;

    @Value("${spring.datasource.druid.master.username}")
    private String userValue;

    @Value("${spring.datasource.druid.master.password}")
    private String passValue;
    private static String url;
    private static String user;
    private static String pass;
    static String sql = "select  * From dbo.qiangzhen order by 2 desc";
    static String existsSql = "select top 1 * from sysObjects where Id=OBJECT_ID(N'dbo.qiangzhen') and xtype='U'";

    @PostConstruct
    public void getDatasourceYml() {
        url = this.urlValue;
        user = this.userValue;
        pass = this.passValue;
    }

    /**
     * 获取SQL Server连接
     *
     * @return
     * @throws SQLException
     */
    public static Connection getConn() throws SQLException {
        // 连接数据库
        return DriverManager.getConnection(url, user, pass);

    }

    /**
     * 获取强震数据表
     *
     * @return
     */
    public static List<Map<String, String>> getGangzhenList() {
        List<Map<String, String>> list = new ArrayList<>();
        try {
            // 连接数据库
            Connection conn = new SQLServerUtil().getConn();
            // 创建一个 Statement 对象来将 SQL 语句发送到数据库。
            Statement stat = conn.createStatement();

            String existsSql = "select top 1 * from sysObjects where Id=OBJECT_ID(N'dbo.qiangzhen') and xtype='U'";
            ResultSet resultSet = stat.executeQuery(existsSql);
            if (!resultSet.next()) {
                log.info("强震事件数据表不存在!");
                close(resultSet, stat, conn);
                return list;
            }
            // 执行sql，取得数据集
            resultSet = stat.executeQuery(sql);
            // 获取列集
            // ResultSetMetaData metaData = resultSet.getMetaData();

            if (resultSet != null) {
                while (resultSet.next()) {
                    Map<String, String> map = new HashMap<>();
                    //  监测仪或测点编号,时间,数据文件路径,烈度值度,各方向最大加速度g,各方向最大位移mm,地震波持续时间s
                    // 监测仪或测点编号
                    map.put("name", resultSet.getString(1));
                    // 时间
                    map.put("time", resultSet.getString(2));
                    // 数据文件路径
                    // map.put("filepath", resultSet.getString(3));
                    // 烈度值度
                    map.put("intensity", resultSet.getString(4));
                    // 各方向最大加速度g
                    map.put("max_acceleration", resultSet.getString(5));
                    // 各方向最大位移mm
                    map.put("max_displacement", resultSet.getString(6));
                    // 地震波持续时间s
                    map.put("seismic_wave", resultSet.getString(7));
                    list.add(map);

                }
                log.info("强震监测数据：【" + list.size() + "】条记录");
            }
            close(resultSet, stat, conn);
        } catch (SQLException e) {
            log.error("SQL Server数据库连接失败", e);
            // e.printStackTrace();
        }
        return list;
    }
    public static List<Map<String, String>> getGangzhenListBanner() {
        List<Map<String, String>> list = new ArrayList<>();
        ;
        try {
            // 连接数据库
            Connection conn = getConn();
            //创建一个 Statement 对象来将 SQL 语句发送到数据库。
            Statement stat = conn.createStatement();

            //String existsSql = "select 时间, 监测仪或测点编号, 烈度值度 from qiangzhen where 时间 in (select Top 20 时间 from qiangzhen group by 时间, 监测仪或测点编号 order by 时间 desc) order by 时间 desc;";
            // String existsSql = "select *, row_number() over (partition by [时间] order by [烈度值度] desc) as group_idx\n" +
            //         "    from qiangzhen order by 时间 desc;";
            ResultSet resultSet = stat.executeQuery(existsSql);
            if (!resultSet.next()) {
                log.info("强震事件数据表不存在!");
                close(resultSet, stat, conn);
                return list;
            }
            String selectSql = "select * from( " +
                    "SELECT MAX(CAST ( [烈度值度] AS money )) AS maxs, " +
                    "       MIN(CAST ( [烈度值度] AS money )) AS mins, " +
                    "       AVG(CAST ( [烈度值度] AS money )) AS avgs,时间 " +
                    "  FROM dbo.qiangzhen  " +
                    "       GROUP BY 时间  " +
                    "       HAVING AVG(CAST ( [烈度值度] AS money ))> 2 and (MAX(CAST ( [烈度值度] AS money ))-MIN(CAST ( [烈度值度] AS money ))) <7 " +
                    "   ) t1 INNER JOIN (select * from dbo.qiangzhen) t2 " +
                    "       on t1.maxs = t2.[烈度值度] AND t1.时间 = t2.时间 " +
                    "       ORDER BY t1.时间 desc ";

            resultSet = stat.executeQuery(selectSql);

            if (resultSet != null) {
                while (resultSet.next()) {
                    Map<String, String> map = new HashMap<>();
                    map.put("maxs", resultSet.getString(1));
                    map.put("mins", resultSet.getString(2));
                    map.put("avgs", resultSet.getString(3));
                    map.put("时间", resultSet.getString(4));
                    map.put("监测仪或测点编号", resultSet.getString(5));
                    // map.put("时间(1)", resultSet.getString(6));
                    map.put("数据文件路径", resultSet.getString(7));
                    map.put("烈度值度", resultSet.getString(8));
                    map.put("各方向最大加速度g", resultSet.getString(8));
                    map.put("各方向最大位移mm", resultSet.getString(10));
                    map.put("地震波持续时间s", resultSet.getString(11));
                    // map.put("group_idx", resultSet.getString(12));
                    list.add(map);
                }
            }
            close(resultSet, stat, conn);
        } catch (SQLException e) {
            log.error("SQL Server数据库连接失败", e);
        }

        return list;
        // Map<String, Map<String, Map<String, String>>> dbRecordMap = new HashMap<>();
        //
        // for (Map<String, String> map : list) {
        //     Map<String, Map<String, String>> singleRecord;
        //     if (dbRecordMap.get(map.get("时间")) != null) {
        //         singleRecord = dbRecordMap.get(map.get("时间"));
        //     } else {
        //         singleRecord = new HashMap<>();
        //     }
        //     singleRecord.put(map.get("group_idx"), map);
        //     dbRecordMap.put(map.get("时间"), singleRecord);
        // }
        //
        // List<Map<String, String>> result = new ArrayList<>();
        //
        // Collection<Map<String, Map<String, String>>> collection = dbRecordMap.values();
        // for (Map<String, Map<String, String>> singleRecord : collection) {
        //     if (singleRecord.size() > 0) {
        //         Map<String, String> maxRecord = singleRecord.get("1");
        //         Map<String, String> minRecord = singleRecord.get(String.valueOf(singleRecord.size()));
        //         if (maxRecord != null && minRecord != null) {
        //             if (maxRecord.get("烈度值度") != null && minRecord.get("烈度值度") != null) {
        //                 if ((Double.parseDouble(maxRecord.get("烈度值度")) - Double.parseDouble(minRecord.get("烈度值度")) > 2) && (Double.parseDouble(maxRecord.get("烈度值度")) - Double.parseDouble(minRecord.get("烈度值度")) < 7)) {
        //                     result.add(maxRecord);
        //                 }
        //             }
        //         }
        //     }
        // }
        //
        // result.sort((arg0, arg1) -> {
        //     Collator instance = Collator.getInstance(Locale.CHINA);
        //     return instance.compare(arg0.get("时间"), arg1.get("时间"));
        // });
        //
        // return result;
    }

    // 连接归还连接池
    public static void close(ResultSet resultSet, Statement statement, Connection connection) {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
            if (statement != null) {
                statement.close();
            }
            if (connection != null) {
                connection.close();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
        List<Map<String, String>> list = SQLServerUtil.getGangzhenList();
        for (int i = 0; i < list.size(); i++) {
            list.get(i).forEach((key, value) -> {
                System.out.println("●" + key + ":" + value);
            });
            System.out.println("================================================");
        }
    }
}
