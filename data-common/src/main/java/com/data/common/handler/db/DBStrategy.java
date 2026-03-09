package com.data.common.handler.db;

import com.data.common.handler.db.entity.DataSourceEntity;

import java.util.List;
import java.util.Map;

/**
 * 数据库策略接口
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/16 11:04
 **/
public interface DBStrategy {

    /**
     * 执行查询sql
     * @author guoyuankun
     * @date 2022/9/16 11:41
     * @param sql
     * @return java.util.List<java.util.Map<java.lang.String,java.lang.String>>
     **/
    List<Map<String, Object>> executeQuery(DataSourceEntity dataSourceEntity, String sql);

    /**
     * 执行查询sql（带参数）
     * @author guoyuankun
     * @date 2022/9/16 11:41
     * @param sql
     * @return java.util.List<java.util.Map<java.lang.String,java.lang.String>>
     **/
    List<Map<String, Object>> executeQuery(DataSourceEntity dataSourceEntity, String sql, List<String> params);



}
