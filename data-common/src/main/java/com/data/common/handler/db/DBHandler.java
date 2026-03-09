package com.data.common.handler.db;

import com.data.common.handler.db.entity.DataSourceEntity;

import java.util.List;
import java.util.Map;

/**
 * 数据库执行sql处理策略
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/16 13:07
 **/
public class DBHandler {

    private DBStrategy dbStrategy;
    private DataSourceEntity dataSourceEntity;

    public DBHandler(DBStrategy dbStrategy, DataSourceEntity dataSourceEntity) {
        this.dbStrategy = dbStrategy;
        this.dataSourceEntity = dataSourceEntity;
    }

    /**
     * 执行查询SQL
     * @author guoyuankun
     * @date 2022/9/16 13:17
     * @param sql sql语句
     * @return java.util.List<java.util.Map<java.lang.String,java.lang.String>>
     **/
    public List<Map<String, Object>> executeQuery(String sql){
        return dbStrategy.executeQuery(dataSourceEntity, sql);
    }

    /**
     * 执行查询SQL(带参数)
     * @author guoyuankun
     * @date 2022/9/16 13:17
     * @param sql sql语句
     * @return java.util.List<java.util.Map<java.lang.String,java.lang.String>>
     **/
    public List<Map<String, Object>> executeQuery(String sql, List<String> params){
        return dbStrategy.executeQuery(dataSourceEntity, sql, params);
    }


}
