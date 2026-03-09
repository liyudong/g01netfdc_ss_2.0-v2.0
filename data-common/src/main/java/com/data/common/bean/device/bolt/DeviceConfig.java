package com.data.common.bean.device.bolt;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Arrays;

/**
 * 入库子模块配置文件属性对象
 *
 * @author liyudong
 */
@Data
public class DeviceConfig implements java.io.Serializable {
    /**
     * 项目名称
     */
    @JSONField(name = "project_name")
    private String projectName;
    /**
     * 项目编号
     */
    @JSONField(name = "project_code")
    private String projectCode;
    @JSONField(name = "device_code")
    private String deviceCode;
    /**
     * 采集仪通信类型，1=tcpClient，2=tcpServer
     */
    @JSONField(name = "tcp_type")
    private int tcpType;
    /**
     * 采集仪ip
     */

    private String ip;
    /**
     * 采集端口
     */

    private int port;
    /**
     * 被监测对象名称(格式：某对象_某采集名称)
     */
    @JSONField(name = "channel_name")
    private String channelName;

    /**
     * 读取数据时间间隔（单位为秒）
     */
    private int interval;
    @JSONField(name = "chl_name_list")
    private Integer[] chlNameList;

    /**
     * 通道地址数组
     */
    @JSONField(name = "chl_address_list")
    private Integer[] chlAddressList;
    /**
     * 每个通道初始值
     */
    @JSONField(name = "chl_initial_val")
    private Integer[] chlInitialVal;
    /**
     * 每个通道是否补码,(取负值)1为补码，其它不补
     */
    @JSONField(name = "chl_short_value")
    private Integer[] chlShortValue;
    /**
     * 通道所属的产品类型
     */
    @JSONField(name = "chl_type")
    private Integer[] chlType;
    /**
     * 通道单位
     */
    @JSONField(name = "chl_unit")
    private String[] chlUnit;
    @JSONField(name = "chl_data_in")
    private Integer[] chlDataIn;
    @JSONField(name = "chl_data_to")
    private Integer[] chlDataTo;
    /**
     * 设备模式
     */
    private String mode;
    /**
     * 处理类
     */
    @JSONField(name = "handle_class")
    private String handleClass;

    @Override
    public String toString() {
        return "DeviceListConfig{" +
                "tcpType=" + tcpType +


                ", ip='" + ip + '\'' +
                ", port=" + port +
                ", channelName='" + channelName + '\'' +
                ", interval=" + interval +
                ", chlAddressList=" + Arrays.toString(chlAddressList) +
                ", chlInitialVal=" + Arrays.toString(chlInitialVal) +
                ", chlShortValue=" + Arrays.toString(chlShortValue) +
                ", chlType=" + Arrays.toString(chlType) +
                ", chlUnit=" + Arrays.toString(chlUnit) +
                ", chlDataIn=" + Arrays.toString(chlDataIn) +
                ", chlDataTo=" + Arrays.toString(chlDataTo) +
                '}';
    }
    private Integer id;
    @JSONField(name = "fan_id")
    private long fanId;
    @JSONField(name = "old_table_name")
    private String oldTableName;
    @JSONField(name = "fan_name")
    private String fanName;
}
