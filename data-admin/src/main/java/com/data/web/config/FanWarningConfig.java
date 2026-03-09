package com.data.web.config;

import com.data.common.utils.StringUtils;
import org.apache.shiro.codec.Base64;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author Liu Haochen
 * @date 2021/12/6 15:41
 */
@Configuration
public class FanWarningConfig {

    //******************************************************************************************************
    String existsOneTable = "select top 1 * from sysObjects where Id=OBJECT_ID(N'dbo.%s') and xtype='U'";

    public String getExistsOneTable(String tableName) {
        return String.format(existsOneTable, tableName);
    }

    //******************************************************************************************************
    // 根据索引表来判断四个表是否存在
    private String existsSql = "SELECT B.name FROM sysindexes A   INNER JOIN sys.objects B ON A.id= B.object_id   " +
            "WHERE B.type= 'U'    AND A.rows > 0   " +
            " AND B.object_id IN ( OBJECT_ID( N'dbo.project_name_first_叶片安全评估结论' ), " +
            "     OBJECT_ID( N'dbo.project_name_first_机组安全评估结论' )," +
            "     OBJECT_ID( N'dbo.project_name_first_法兰盘安全评估结论' ), " +
            "     OBJECT_ID( N'dbo.project_name_first_基础和塔筒安全评估结论' ) )";

    public String getExistsSql(Environment env) {
        String table_first = env.getProperty("fan_project_name");
        table_first = table_first == null ? "" : table_first;
        String new_existsSql = StringUtils.replace(existsSql, "project_name_first", table_first);
        return new_existsSql;
    }
    //******************************************************************************************************

    private String firstSql = " SELECT  " +
            "         ISNULL(t.监测对象名称或编号,'') AS complete," +
            "         ISNULL(t.时间,'' )            AS times," +
            "         ISNULL(t.安全评估结论,'未监测') AS result," +
            "         ISNULL(t.警告状态, '')         AS state " +
            "    FROM dbo.";

    public String getFirstSql() {
        return firstSql;
    }

    //******************************************************************************************************
    private String lastSql = " AS t ORDER BY   CASE WHEN  t.监测对象名称或编号 IS NULL THEN 1 ELSE 0 END ASC ";

    public String getLastSql() {
        return lastSql;
    }

    //******************************************************************************************************
    private Map<String, String> tableName = null;

    public Map<String, String> getTableName(Environment env) {
        String table_first = env.getProperty("fan_project_name");
        table_first = table_first == null ? "" : table_first;
        if (tableName == null) {
            tableName = new LinkedHashMap<>();
            tableName.put(table_first + "_叶片安全评估结论", "y");
            tableName.put(table_first + "_机组安全评估结论", "j");
            tableName.put(table_first + "_法兰盘安全评估结论", "f");
            tableName.put(table_first + "_基础和塔筒安全评估结论", "jt");
        }
        return tableName;
    }

    //******************************************************************************************************
    private String latelyTimeDataSql = "SELECT * FROM dbo.%s  t  WHERE DateDiff(mm,t.[时间],(SELECT MAX([时间]) FROM dbo.%s))=0 ORDER BY t.[时间] DESC;";

    public String getLatelyTimeDataSql(String tableName) {
        return String.format(latelyTimeDataSql, tableName, tableName);
    }

    //******************************************************************************************************
    private String fanMonitorDataSql = "SELECT * FROM dbo.%s AS t " +
            "WHERE t.[时间] BETWEEN CONVERT(DATE,'%s') and CONVERT(DATE,'%s') " +
            "ORDER BY t.[时间] DESC";

    public String getFanMonitorDataSql(String... param) {
        return String.format(fanMonitorDataSql, param);
    }

    //******************************************************************************************************
    public static void main(String[] args) throws Exception {
        // String a = "love23next234csdn3423javaeye";
        // String regEx = "[^0-9]";
        // Pattern p = Pattern.compile(regEx);
        // Matcher m = p.matcher(a);
        // System.out.println(m.replaceAll("").trim());
        KeyGenerator keygen = KeyGenerator.getInstance("AES");
        SecretKey deskey = keygen.generateKey();
        System.out.println(Base64.encodeToString(deskey.getEncoded()));

        System.out.println(new FanWarningConfig().getFanMonitorDataSql(new String[]{"1", "2", "3", "4"}));
    }

    // private String fanWaingSql = "SELECT " +
    //         " ISNULL(y.监测对象名称或编号, '' ) AS num_y, " +
    //         " ISNULL(jt.监测对象名称或编号, '' ) AS num_jt, " +
    //         " ISNULL(j.监测对象名称或编号, '' ) AS num_j, " +
    //         " ISNULL(f.监测对象名称或编号, '' ) AS num_f, " +
    //         " ISNULL(y.时间, '' ) AS times, " +
    //         " ISNULL(y.安全评估结论, '未监测' ) AS y_result,  " +
    //         " ISNULL(y.警告状态, '' ) AS y_state, " +
    //         " ISNULL(jt.安全评估结论, '未监测' ) AS jt_result, " +
    //         " ISNULL(jt.警告状态, '' ) AS jt_state, " +
    //         " ISNULL(f.安全评估结论, '未监测' ) AS f_result, " +
    //         " ISNULL(f.警告状态, '' ) AS f_state, " +
    //         " ISNULL(j.安全评估结论, '未监测' ) AS j_result, " +
    //         " ISNULL(j.警告状态, '' ) AS j_state  " +
    //         "FROM " +
    //         " dbo.广西兴安坵坪风电场_叶片安全评估结论 AS y " +
    //         " FULL JOIN dbo.广西兴安坵坪风电场_基础和塔筒安全评估结论 AS jt ON y.监测对象名称或编号 = jt.监测对象名称或编号 " +
    //         " FULL JOIN dbo.广西兴安坵坪风电场_机组安全评估结论 AS j ON y.监测对象名称或编号 = j.监测对象名称或编号 " +
    //         " FULL JOIN dbo.广西兴安坵坪风电场_法兰盘安全评估结论 AS f ON y.监测对象名称或编号 = f.监测对象名称或编号  " +
    //         "ORDER BY " +
    //         "CASE WHEN  y.监测对象名称或编号 IS NULL THEN 1 ELSE 0 END ASC, " +
    //         "CASE WHEN  j.监测对象名称或编号 IS NULL THEN 1 ELSE 0 END ASC, " +
    //         "CASE WHEN  f.监测对象名称或编号 IS NULL THEN 1 ELSE 0 END ASC, " +
    //         "CASE WHEN jt.监测对象名称或编号 IS NULL THEN 1 ELSE 0 END ASC ";

}
