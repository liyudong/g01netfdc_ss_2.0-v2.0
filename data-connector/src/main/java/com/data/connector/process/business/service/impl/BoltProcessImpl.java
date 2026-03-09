package com.data.connector.process.business.service.impl;

import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.ICustomerFanService;
import com.data.common.bean.device.DeviceModel;
import com.data.common.bean.device.OriginData;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.container.CustomizedLinkedHashMap;
import com.data.common.utils.ByteUtil;
import com.data.common.utils.CRC16;
import com.data.connector.ConnectorGlobal;
import com.data.connector.communication.client.DeviceClient;
import com.data.connector.communication.server.DeviceServer;
import com.data.connector.process.business.service.DeviceProcessService;
import com.data.connector.scheduling.TaskManager;
import com.data.connector.util.ConnectionUtil;
import com.data.sqlserver.DatabaseOperationInf;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author liyudong
 * @version 1.0
 * @description 螺栓采集仪处理
 * @date 2023/10/16 09:03:22
 */
@Service("BOLT_HANDLE")
@Slf4j
public class BoltProcessImpl implements DeviceProcessService {
    //操作锁，删除，增加设备时需要同步
    private final Object operateLock = new Object();

    @Autowired
    private TaskManager taskManager;

    @Autowired
    private DatabaseOperationInf databaseOperationService;
    @Autowired
   private ICustomerFanService fanService;
    @Autowired
   private ICustomerProjectService projectService;

    @Override
    public void readChannel(DeviceModel device, byte[] data) {
        long address = data[0]&0xFF;
        BoltDeviceInstance instance = (BoltDeviceInstance) device;
        instance.setChannelData(address, data);
    }

    /**
     * 发送查询命令
     *
     * @param device      设备
     * @param address 数据
     * @param cmd     命令
     */
    @Override
    public void sendChannelQueryCmd(DeviceModel device, int address, String cmd) {
        try{
            BoltDeviceInstance instance = (BoltDeviceInstance) device;
            String addressHex = address < 16 ? "0" + Integer.toHexString(address) : Integer.toHexString(address);
            addressHex = addressHex.toUpperCase();
            StringBuilder direct = new StringBuilder(addressHex);

            direct.append(" ").append(cmd);
            // 3、追加4校验码
            String crc16 = CRC16.getCRC(direct.toString());
            direct.append(" ").append(crc16);


            // 4、发送完整指令
            String directAll = direct.toString().replaceAll("\\s*", "");
            ChannelHandlerContext ctx = ConnectorGlobal.channelMap.get(instance.getDeviceCode());
            ByteBuf buffer = Unpooled.wrappedBuffer(ByteUtil.hexStr2Byte(directAll));
            if (ctx != null) {
                ctx.writeAndFlush(buffer);
                log.info("send instruction code={},ip={} address={},content={}",((BoltDeviceInstance) device).getDeviceCode(), device.ip(), address, directAll);

            } else {
                log.error(" get ctx fail ,code={},maybe not register or device is not connect", instance.getDeviceCode());
            }
        }catch (Exception e){
            log.error("error:",e);
        }

    }


    /**
     * 删除设备
     *
     * @param instance 设备信息
     */
    @Override
    public void removeDevice(DeviceModel instance) {
        BoltDeviceInstance device = (BoltDeviceInstance) instance;

        synchronized (operateLock) {

            ChannelHandlerContext ctx = ConnectorGlobal.channelMap.get(device.getDeviceCode());
            ConnectorGlobal.channelMap.remove(device.getDeviceCode());
            if (ctx != null) {
                log.info("shutdown ctx instance {}", device.getDeviceCode());
                ctx.close();
            }


            DeviceClient client = ConnectorGlobal.ClientInstanceMap.get(device.getDeviceCode());
            if (client != null) {
                client.close();

                log.info("shutdown DeviceClient instance {}", device.getDeviceCode());
            }
            ConnectorGlobal.ClientInstanceMap.remove(device.getDeviceCode());

            //删除ip和device的对应关系
              //设备为客户端
            ConnectorGlobal.ipToDeviceCodeMap.remove(device.getIp());

            //设备为服务端
            ConnectorGlobal.ipToDeviceCodeMap.remove(device.getIp()+ConnectorGlobal.split+device.getPort());

            //删除sessionId
            ConnectorGlobal.sessionMapToDeviceCodeMap.forEach((k,v)->{
                if(v.equals(device.getDeviceCode())){
                    ConnectorGlobal.sessionMapToDeviceCodeMap.remove(k);
                }
            });



            //关闭设备自身处理任务
            DeviceModel oldDeviceBean = ConnectorGlobal.deviceInstanceMap.get(device.getDeviceCode());

            if (oldDeviceBean != null) {
                log.info("shutdown self DeviceConfigBean task {}", device.getDeviceCode());
                oldDeviceBean.closeSelf();

            }
            ConnectorGlobal.deviceInstanceMap.remove(device.getDeviceCode());

            //关闭自身任务
            log.info("task manager shutdown this device={}", device.getDeviceCode());
            taskManager.stop(device);
        }
    }

    /**
     * 添加设备
     *
     * @param device 设备信息
     */
    @Override
    public void addDevice(DeviceModel device) {

        synchronized (operateLock) {
            BoltDeviceInstance instance = (BoltDeviceInstance) device;


            instance.setInitChannelFlagLinkedHashMap(new CustomizedLinkedHashMap<>(instance.getChannelList().size()));
            //设置产品MAP
            instance.setProductMap(ConnectorGlobal.productMap);
            //初始化通道MAP
            List<ChannelConfigBean> channelList = instance.getChannelList();
            Map<Long, ChannelConfigBean> channelConfigBeanMap = new HashMap<>();
            channelList.forEach(a -> {
                channelConfigBeanMap.put((long) a.getAddress(), a);
            });
            instance.setChannelMap(channelConfigBeanMap);
            //设置数据保存队列
            instance.setDataQueue(ConnectorGlobal.dataQueue);

            //设置命令发送队列
            instance.setDelayQueue(ConnectorGlobal.delayQueue);
            //设备实例
            ConnectorGlobal.deviceInstanceMap.put(instance.getDeviceCode(), instance);
            //加入任务管理器
            taskManager.add(instance);

            log.info("receive addDevice ip= {}, port={},code={}", instance.getIp(), instance.getPort(), instance.getDeviceCode());
            new Thread(() -> {
                log.info("add device={},mode={}", instance.getDeviceCode(), instance.getMode());
                    //设备为服务端，程序需要建立客户端连接
                if (instance.getMode().equals("SERVER")) {
                    DeviceClient client = new DeviceClient(instance.getIp(), instance.getPort(), this);
                    ConnectorGlobal.ClientInstanceMap.put(instance.getDeviceCode(), client);
                    //设置服务端ip+port对应deviceCode的关系
                    ConnectorGlobal.ipToDeviceCodeMap.put(instance.getIp()+ConnectorGlobal.split+instance.getPort(),instance.getDeviceCode());
                    client.start(client);
                } else {

					try {
                        DeviceServer server = new DeviceServer(instance.getPort(), this);
						server.run();
					}
					catch (Exception e) {
					   log.error("error:",e);
					}



                }

            }).start();
        }
    }


    @Override
    public void checkLocalDeviceConfig(DataConfigBean bean) {

    }


    @Override
    public void modifyBaud(byte address, byte[] data) {

    }

    @Override
    public void resetZero(byte address, byte[] data) {

    }

    @Override
    public void readAddress(byte address) {

    }

    @Override
    public void readBaud(byte address) {

    }

    @Override
    public void readResetZeroAngle(byte address) {

    }

    @Override
    public void readSingleRoundAngle(byte address) {

    }

    @Override
    public void readRoundCount(byte address) {

    }

    @Override
    public void readTemperature(byte address) {

    }

    @Override
    public void readVer(byte address) {

    }


    @Override
    public void boltDataInit(String deviceCode, Long address) {
        log.info("init:deviceCode={},address={}", deviceCode, address);

        new Thread(() -> {
            DeviceModel device = ConnectorGlobal.deviceInstanceMap.get(deviceCode);
            if(device!=null){
                device.executeInitCommand(address);
            }



        }).start();

    }

    @Override
    public void backUpOldTableName(DeviceModel oldDevice) {
        BoltDeviceInstance instance = (BoltDeviceInstance) oldDevice;
        Map<Long, CustomerFan> fanMap = new HashMap<>();
        List<CustomerFan> fanList = fanService.selectCustomerFanList(new CustomerFan());
        fanList.forEach(a->{
            fanMap.put(a.getId(),a);
        });
        Map<Long, CustomerProject> projectMap = new HashMap<>();
        List<CustomerProject> projectList = projectService.selectAll();
        projectList.forEach(a->{
            projectMap.put(a.getId(),a);
        });
        CustomerFan fan = fanMap.get(instance.getFanId());
        String fanName = fanMap.get(instance.getFanId())==null?"":fanMap.get(instance.getFanId()).getFanName();
        String projectName = projectMap.get(fan.getProId()==null?0:fan.getProId()).getProName();
        String oldTableName = projectName+"_"+fanName+"_"+instance.getChannelName();

        SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
        String dateStr = sf.format(new Date());
        String sql = "EXEC sp_rename '"+oldTableName+ "' ,'"+oldTableName+"_"+dateStr+"' ";
        databaseOperationService.executeSql(sql,null,false);
        //todo  需要考虑表重命名失败的可能
    }

    @Override
    public void handleData(ChannelHandlerContext ctx, byte[] data) {
        String channelId = ctx.channel().id().asLongText();
        String oriStrData = ByteUtil.toString(data);
        log.info("receive data{}", oriStrData);
        //判断是否为注册包
        if (data[1] == 0x08) {

            byte[] codeData = new byte[4];
            System.arraycopy(data, 2, codeData, 0, 4);
            String code = new String(codeData, StandardCharsets.UTF_8);
            log.info(" receive register data{},code={}", channelId, code);
            ConnectorGlobal.sessionMapToDeviceCodeMap.put(channelId, code);
            ConnectorGlobal.channelMap.put(code, ctx);
            return;
        }
        //获取设备编码
        String deviceCode = ConnectorGlobal.sessionMapToDeviceCodeMap.get(channelId);
        if (deviceCode != null) {
            DeviceModel device = ConnectorGlobal.deviceInstanceMap.get(deviceCode);
            if (device == null) {
                log.error("deviceCode={} not config,please config set", deviceCode);
                return;
            }
            //验证数据
            boolean validateResult = ConnectionUtil.validateData(oriStrData);
            if (validateResult) {
                //组装数据
                OriginData originData = new OriginData();
                originData.setDevice(device);
                originData.setData(data);
                originData.setChannelId(channelId);
                //放入系统队列处理，准备发mq
                ConnectorGlobal.originDataQueue.add(originData);
            } else {
                log.error("data check bit wrong:{}", oriStrData);
            }

        } else {
            log.error("form ip={} not register", ctx.channel().remoteAddress());

        }
    }



}

