package com.data.bolt.device.service;

import com.data.common.bean.common.SqlParamBean;
import com.data.common.bean.common.TreeNode;
import com.data.common.bean.device.bolt.BoltDeviceInstance;

import java.util.List;
import java.util.Map;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备接口
 * @date 2023/10/31 15:25:37
 */
public interface DeviceService {
    /**
     * 设备初始化树
     * @return
     */
    List<TreeNode> deviceTree();
   //  WarnColorEnums judgeFanLastFiveMinutesData(List<Map<String, Object>> fanDataList) ;
    /**
     * 获取表的最后一条记录
     * @param tableName
     * @return
     */
    public Map<String,Object> top(String tableName,int size);

    /**
     * 最近24小时内记录
     * @param tableName
     * @return
     */
    public List<Map<String,Object>> last24Hours(String tableName,int size);
    public List<Map<String,Object>> executeSql(String sql, List<SqlParamBean> params);
    public void executeSqlNoReturn(String sql, List<SqlParamBean> params);
    public List<Map<String,Object>> lastTop5Past5Minutes(String tableName);
    default boolean exitsTable(String tableName){
        tableName= tableName.replaceAll("\\[|\\]","");
        String sql = "SELECT 1\n" +
                "    FROM sys.tables\n" +
                "    WHERE name = '" + tableName + "'";
        List<Map<String, Object>> resultMap = executeSql(sql, null);
        if (resultMap.isEmpty()) {
            return false;
        }
        return true;

    }
    default String getTableName(BoltDeviceInstance instance){
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("[");
        stringBuilder.append(instance.getProjectName());
        stringBuilder.append("_");
        stringBuilder.append(instance.getFanName());
        stringBuilder.append("_");
        stringBuilder.append(instance.getChannelName());
        stringBuilder.append("]");
        return stringBuilder.toString();
    }
    default  boolean exitsTable(BoltDeviceInstance instance){
        String tableName = getTableName(instance);
        return exitsTable(tableName);
    }

}
