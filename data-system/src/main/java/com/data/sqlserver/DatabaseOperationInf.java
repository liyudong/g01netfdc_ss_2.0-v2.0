package com.data.sqlserver;

import com.data.common.bean.common.SqlParamBean;

import java.util.List;
import java.util.Map;

/**
 * @author liyudong
 * @version 1.0
 * @description 原生数据库操作接口
 * @date 2023/10/31 15:33:54
 */
public interface DatabaseOperationInf {
    public  List<Map<String, Object>> executeSql(String sql, List<SqlParamBean> paramsList, boolean isReturn);
    public List<Map<String, Object>> last5Minutes(String tableName);
    default boolean exitsTable(String tableName){

        String sql = "SELECT 1\n" +
                "    FROM sys.tables\n" +
                "    WHERE name = '" + tableName + "'";
        List<Map<String, Object>> resultMap = executeSql(sql, null,true);
        if (resultMap.isEmpty()) {
            return false;
        }
        return true;

    }
}
