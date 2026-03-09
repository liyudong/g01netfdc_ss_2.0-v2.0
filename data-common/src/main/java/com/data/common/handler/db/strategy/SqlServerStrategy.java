package com.data.common.handler.db.strategy;

import com.data.common.handler.db.DBStrategy;
import com.data.common.handler.db.entity.DataSourceEntity;
import com.data.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 这是一段描述
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/16 11:32
 **/
public class SqlServerStrategy implements DBStrategy {

    private static final Logger log = LoggerFactory.getLogger(SqlServerStrategy.class);

    /** 数据库jdbc URL */
    private static final String URL = "jdbc:sqlserver://192.168.3.146:1433;DatabaseName=国华东台风电场;";
    /** 数据库 账号 */
    private static final String USER = "sa";
    /** 数据库 密码 */
    private static final String PASS = "123456";



    /**
     * 获取SQL Server连接
     * @return SQL Server连接
     * @throws SQLException
     */
    private Connection getConn() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /**
     * 获取SQL Server连接
     * @return SQL Server连接
     * @throws SQLException
     */
    private Connection getConn(DataSourceEntity dataSourceEntity) throws SQLException {
        return DriverManager.getConnection(dataSourceEntity.getUrl(), dataSourceEntity.getUser(), dataSourceEntity.getPass());
    }

    /**
     * 连接归还连接池
     * @author guoyuankun
     * @date 2022/9/16 11:39
     * @param resultSet     结果集
     * @param statement     声明
     * @param connection    SQL Server连接
     **/
    private void close(ResultSet resultSet, Statement statement, Connection connection) {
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

    @Override
    public List<Map<String, Object>> executeQuery(DataSourceEntity dataSourceEntity, String sql) {
        return executeQuery(dataSourceEntity, sql, null);
    }

    @Override
    public List<Map<String, Object>> executeQuery(DataSourceEntity dataSourceEntity, String sql, List<String> params) {
        if(StringUtils.isEmpty(sql)){
            return null;
        }

        List<Map<String, Object>> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stat = null;
        ResultSet resultSet = null;
        try {
            // 连接数据库
            conn = getConn(dataSourceEntity);
            // 创建一个 Statement 对象来将 SQL 语句发送到数据库。
            stat = conn.prepareStatement(sql);
            // 设置参数
            if(params != null && params.size() > 0){
                for (int i = 0; i < params.size(); i++) {
                    stat.setString(i+1, params.get(i));
                }
            }
            // 执行sql，取得数据集
            resultSet = stat.executeQuery();

            if (resultSet != null) {
                while (resultSet.next()) {
                    Map<String, Object> map = new LinkedHashMap<>();
                    // 9通道：峰值、有效值、均值、主频率值
                    AtomicInteger c = new AtomicInteger(1);
                    // 时间
                    map.put("time", resultSet.getString(c.getAndIncrement()));
                    // 峰值（peak）
                    map.put("peak_1", resultSet.getFloat(c.getAndIncrement()));
                    map.put("peak_2", resultSet.getFloat(c.getAndIncrement()));
                    map.put("peak_3", resultSet.getFloat(c.getAndIncrement()));
                    map.put("peak_4", resultSet.getFloat(c.getAndIncrement()));
                    map.put("peak_5", resultSet.getFloat(c.getAndIncrement()));
                    map.put("peak_6", resultSet.getFloat(c.getAndIncrement()));
                    map.put("peak_7", resultSet.getFloat(c.getAndIncrement()));
                    map.put("peak_8", resultSet.getFloat(c.getAndIncrement()));
//                    map.put("peak_9", resultSet.getFloat(c.getAndIncrement()));
                    // 有效值（effective）
                    /*map.put("effective_1", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_2", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_3", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_4", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_5", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_6", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_7", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_8", resultSet.getString(c.getAndIncrement()));
                    map.put("effective_9", resultSet.getString(c.getAndIncrement()));
                    // 均值（average）
                    map.put("average_1", resultSet.getString(c.getAndIncrement()));
                    map.put("average_2", resultSet.getString(c.getAndIncrement()));
                    map.put("average_3", resultSet.getString(c.getAndIncrement()));
                    map.put("average_4", resultSet.getString(c.getAndIncrement()));
                    map.put("average_5", resultSet.getString(c.getAndIncrement()));
                    map.put("average_6", resultSet.getString(c.getAndIncrement()));
                    map.put("average_7", resultSet.getString(c.getAndIncrement()));
                    map.put("average_8", resultSet.getString(c.getAndIncrement()));
                    map.put("average_9", resultSet.getString(c.getAndIncrement()));
                    // 主频率值（primary_frequency）
                    map.put("frequency_1", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_2", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_3", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_4", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_5", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_6", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_7", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_8", resultSet.getString(c.getAndIncrement()));
                    map.put("frequency_9", resultSet.getString(c.getAndIncrement()));*/

                    list.add(map);
                }
                log.info("螺栓监测数据：【" + list.size() + "】条记录");
            }
        } catch (SQLException e) {
            log.error("SQL Server数据库连接失败", e);
        }finally {
            //关闭连接池
            close(resultSet, stat, conn);
        }
        return list;
    }


}
