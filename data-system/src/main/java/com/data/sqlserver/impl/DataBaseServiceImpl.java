package com.data.sqlserver.impl;

import com.data.common.bean.common.SqlParamBean;
import com.data.sqlserver.DatabaseOperationInf;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author liyudong
 * @version 1.0
 * @description 数据库原生语句实现
 * @date 2023/10/31 15:34:34
 */
@Service("native_sql_service")
@Slf4j
public class DataBaseServiceImpl implements DatabaseOperationInf {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;


    @Override
    public List<Map<String, Object>> executeSql(String sql, List<SqlParamBean> params, boolean isReturn) {

        log.info("{}", sql);
        List<Map<String, Object>> resultList = new ArrayList<>();
        try (
                SqlSession session = sqlSessionFactory.openSession();
                Connection con = session.getConnection();
                PreparedStatement statement = con.prepareStatement(sql);


        ) {
            if (params != null) {
                for (int i = 0; i < params.size(); i++) {
                    statement.setObject(i + 1, params.get(i));
                }
            }
            try (ResultSet rs = statement.executeQuery()) {
                ResultSetMetaData metaRowData = rs.getMetaData();
                int columnCount = metaRowData.getColumnCount();
                Map<Integer, String> colummMap = new HashMap<>();
                for (int i = 0; i < columnCount; i++) {
                    colummMap.put(i, metaRowData.getColumnName(i + 1));
                }
                while (rs.next()) {
                    Map<String, Object> dataMap = new HashMap<>();
                    resultList.add(dataMap);
                    colummMap.forEach((k, v) -> {
                        try {

                            dataMap.put(v, rs.getObject(v));
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultList;
    }

    @Override
    public List<Map<String, Object>> last5Minutes(String tableName) {
        if (exitsTable(tableName)) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime fiveMinutesBefore = now.minusMinutes(5);
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            String fiveMinutesBeforeStr = df.format(fiveMinutesBefore);
            String sql = "SELECT  * FROM " + tableName + " where 时间>'" + fiveMinutesBeforeStr + "' order by 时间  desc";
            ;

            return executeSql(sql, null, true);
        }
        return new ArrayList<>();
    }
}
