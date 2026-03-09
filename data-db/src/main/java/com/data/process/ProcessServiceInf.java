package com.data.process;



import com.data.common.bean.common.SqlParamBean;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;

import java.util.List;
import java.util.Map;

/**
 * @author liyudong
 * @version 1.0
 * @description 业务入库处理
 * @date 2023/10/16 17:37:02
 */
public interface ProcessServiceInf {
    /**
     * 创建表
     * @param bean
     * @param <T>
     */
    public <T> void createTable(T bean);

    /**
     * 插入记录
     * @param bean
     * @param <T>
     */
    public <T> void insertRecord(T bean);



    /**
     * 建表插入字段
     * @param fieldName 字段名称
     * @param fieldType 字段类型
     * @param size 字段长度
     * @param isNull 是否可以为空
     * @param defaultValue 默认值
     * @return
     */
    public String createField(String fieldName, String fieldType, Integer size, boolean isNull,String defaultValue);

    /**
     * 执行sql语句
     * @param sql
     * @param
     */
    public Map<Integer,Object> executeSql(String sql, List<SqlParamBean> paramsList, boolean isReturn);


    public <T> void insertLogicData(T bean);




    void insertSingleChannelInitData(ChannelConfigBean record);

    /**
     * 处理通道数据
     * @param channelConfigBean 通道数据
     * @param deviceData 采集仪
     *
     */
    void handleChannelData(ChannelConfigBean channelConfigBean, BoltDeviceInstance deviceData);
    Map<String,String> oldTableFieldsMap(String table);
    Map<String,String> newTableFiledMap(BoltDeviceInstance deviceData);
    boolean compareCurrentInstanceAndOldTable(BoltDeviceInstance deviceData);
    void backUpOldTableName(BoltDeviceInstance oldDevice);
}
