package com.data.connector;

import com.data.common.bean.device.DeviceDataBean;
import com.data.common.bean.device.DeviceModel;
import com.data.common.bean.device.OriginData;
import com.data.common.bean.device.bolt.*;


import com.data.connector.communication.client.DeviceClient;
import com.data.connector.communication.server.DeviceServer;
import io.netty.channel.ChannelHandlerContext;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author liyudong
 * @version 1.0
 * @description 全局配置类
 * @date 2023/10/13 13:37:35
 */
public class ConnectorGlobal {
    /**
     *业务数据阻塞队列;经过处理后的数据
     */
  public static BlockingQueue<DeviceDataBean> dataQueue = new LinkedBlockingQueue<DeviceDataBean>();
  /**
   * 原始数据缓存队列;接收到tcp的数据
   */
  public static  BlockingQueue<OriginData> originDataQueue = new LinkedBlockingQueue<OriginData>();

    /**
     * 设备命令延迟队列
     */
  public static  DelayQueue<DelayRequest<DeviceQueryCmd>> delayQueue = new DelayQueue<DelayRequest<DeviceQueryCmd>>();
  /**
   * 产品类型列表
   */
  public  static ConcurrentHashMap<Integer, ProductTypeBean> productMap = new ConcurrentHashMap<>();


  /**
   * 全局任务标志
   */
  public static AtomicBoolean globalRunningFlag = new AtomicBoolean(true);
  /**
   * 全局server端实例
   */
  public static DeviceServer deviceServer = null;





  /**
   * 客户端类实例 (deviceCode,DeviceClient)
   *
   *
   */
  public static ConcurrentHashMap<String, DeviceClient> ClientInstanceMap = new ConcurrentHashMap<String, DeviceClient>();
  /**
   *
   *key =deviceCode
   *
   */
 public static ConcurrentHashMap<String, ChannelHandlerContext > channelMap = new ConcurrentHashMap<>();
  /**
   * key 为deviceCode
   */
  public  static ConcurrentHashMap<String,DeviceModel> deviceInstanceMap = new ConcurrentHashMap<>();

  /**
   * ip+port的分隔符
   */
  public  static final  String split = "_";
  /**
   * session-id和device_code对应关系
   */
  public static  ConcurrentHashMap<String,String> sessionMapToDeviceCodeMap = new ConcurrentHashMap<>();
    /**
     * 设备服务端 ：ip_port和 deviceCode的关系
     * 设备客户端： ip和deviceCode
     */
  public static ConcurrentHashMap<String,String> ipToDeviceCodeMap = new ConcurrentHashMap<>();

}
