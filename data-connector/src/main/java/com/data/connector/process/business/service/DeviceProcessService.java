package com.data.connector.process.business.service;

import java.util.Map;

import com.data.common.bean.device.DeviceModel;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.enums.DeviceModeEnum;
import io.netty.channel.ChannelHandlerContext;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备处理接口
 * @date 2023/10/16 08:59:45
 */
public interface DeviceProcessService {

    /**
     * 读取通道信息
     * @param device
     * @param data
     */
    //读取通道信息
    void readChannel(DeviceModel device, byte[] data);

    /**
     * 发送通道命令
     * @param ip 来源IP
     * @param address 数据
     * @param cmd 命令
     */
    void sendChannelQueryCmd(DeviceModel device, int address, String cmd);

    /**
     * 删除设备
     * @param device 设备信息
     */
    void removeDevice(DeviceModel device);

    /**
     * 添加设备
     * @param device 设备信息
     */
    void addDevice(DeviceModel device);



    /**
     * 检查本地和管理端配置是否一致
     * @param bean 设备配置信息
     */
   void checkLocalDeviceConfig(DataConfigBean bean);




    /**
     *
     * @param data 4个字节
     */
   void modifyBaud(byte address,byte[] data);

    /**
     * 角度置0
     * @param data 2字节
     */
   void resetZero(byte address,byte[] data);

   void readAddress(byte address);

    /**
     * 读波特率
     * @param address 地址
     */
   void readBaud(byte address);

    /**
     * 读置零角度
     * @param address 地址
     */
   void readResetZeroAngle(byte address);

    /**
     * 读单圈角度
     * @param address 地址
     */
   void readSingleRoundAngle(byte address);

    /**
     * 读圈数
     * @param address 地址
     */
   void readRoundCount(byte address);

    /**
     * 读温度
     * @param address 地址
     */

   void readTemperature(byte address);

    /**
     * 读取版本号
     * @param address 地址
     */
   void readVer(byte address);

    /**
     * 初始化数据
     * @param deviceCode 设备编码
     * @param address 地址
     */
    /**
     * 初始化设备数据
     * @param ip 采集仪IP
     * @param port 采集仪作为服务端时的端口
     * @param mode 采集仪模式
     * @param address 通道地址
     */
    void boltDataInit(String deviceCode, Long address);

  void backUpOldTableName(DeviceModel oldDevice);
  void handleData(ChannelHandlerContext ctx,byte[] data);



}
