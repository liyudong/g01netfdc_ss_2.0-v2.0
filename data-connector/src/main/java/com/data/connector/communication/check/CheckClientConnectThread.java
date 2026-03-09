package com.data.connector.communication.check;

import com.data.common.bean.device.DeviceModel;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.connector.ConnectorGlobal;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liyudong
 * @version 1.0
 * @description 检查客户端通道连接情况
 * @date 2023/10/17 16:54:20
 */
@Slf4j
public class CheckClientConnectThread implements Runnable{
    @Override
    public void run() {
        log.info("需要检查的客户端连接地址长度={}", ConnectorGlobal.ClientInstanceMap.size());
        //遍历需要检查的客户端实例
        ConnectorGlobal.ClientInstanceMap.forEach((k, v)->{


            DeviceModel instance = ConnectorGlobal.deviceInstanceMap.get(k);

                if(instance!=null&&instance.getDeviceMode().equals("SERVER")){
                    //查看连接缓冲实例是否有通道信息，若没有，重新连接，重新放入,见客户端channelActive方法
                    if(ConnectorGlobal.channelMap.get(k)==null){
                        //需要建立连接
                        log.info("channel is not exit ,need connect");

                        v.reconnect();
                    }else{
                        if(v.getF()!=null){
                                //如果存在，检查客户端是否可写，如果不可写，则重连
                            if(!v.getF().channel().isWritable()){

                                v.reconnect();
                            }
                        }
                    }
                }


            log.info("check ip={}",k);

        });



    }
}
