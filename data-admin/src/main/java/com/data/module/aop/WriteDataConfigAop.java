package com.data.module.aop;

import com.data.bolt.device.service.ProjectConfigInf;
import com.data.common.bean.device.DeviceModel;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.utils.spring.SpringUtils;
import com.data.connector.process.business.service.DeviceProcessService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author liyudong
 * @version 1.0
 * @description 拦截写入配置文件
 * @date 2023/10/18 15:38:34
 */
@Aspect
@Component
@Slf4j
public class WriteDataConfigAop {
    @Autowired
    private ProjectConfigInf projectConfigService;

    @Pointcut("execution(* com.data.bolt.device.service.impl.ProjectConfigImpl.writeDataConfig(..))")
    public void doWriteDataConfig() {

    }

    @AfterReturning(pointcut = "doWriteDataConfig()", returning = "resultValue")
    public void addDoWriteDataConfigAfterReturning(JoinPoint jp, Object resultValue) {
        new Thread(() -> {
            Object[] args = jp.getArgs();
            DataConfigBean bean = (DataConfigBean) args[0];
            try {
                log.info("配置文件写入成功后拦截");

                //要写入的配置文件
                List<BoltDeviceInstance> deviceList = bean.getDeviceList();
                //最新的配置
                Map<String, DeviceModel> newConfigMap = new HashMap<>();
                for (BoltDeviceInstance deviceConfigBean : deviceList) {
                    newConfigMap.put(deviceConfigBean.getDeviceCode(), deviceConfigBean);
                }
                projectConfigService.getOldConfigBean();
                //修改前的配置列表
                Map<String, DeviceModel> oldDeviceMap = getOldDeviceMap();
                //检查是否需要修改原有device或者删除
                checkNeedDeviceChangeOrDelete(newConfigMap, oldDeviceMap);
                //检查是否需要增加device
                checkNeedAddDevice(newConfigMap,oldDeviceMap);

            } catch (Exception e) {
                e.printStackTrace();
            }


        }).start();

    }

    private void checkNeedDeviceChangeOrDelete(Map<String, DeviceModel> newConfigMap, Map<String, DeviceModel> oldDeviceMap) {
        //采集模块MAP
        //首先清理垃圾数据，防止数据采集端采集不存在或者删除的设备
        oldDeviceMap.forEach((k, v) -> {
            //清理垃圾数据
            if (newConfigMap.get(k) == null) {
                ((DeviceProcessService) SpringUtils.getBean(v.getHandle())).removeDevice(v);

            } else {


                deviceChange(newConfigMap.get(k), v);


            }
        });
    }
    private void checkNeedAddDevice(Map<String, DeviceModel> newConfigMap, Map<String, DeviceModel> oldDeviceMap){
        //采集端不存在，需要增加客户端
        newConfigMap.forEach((k, v) -> {

            if (oldDeviceMap.get(k) == null) {
                ((DeviceProcessService) SpringUtils.getBean(v.getHandle())).addDevice(v);
            }
        });
    }

    /**
     * IP改变
     *
     * @param newBean 修改后
     * @param oldBean 修改前
     */
    private void deviceChange(DeviceModel newBean, DeviceModel oldBean) {
        //需要删除原来的，重新新增
        ((DeviceProcessService) SpringUtils.getBean(newBean.getHandle())).removeDevice(oldBean);
        ((DeviceProcessService) SpringUtils.getBean(newBean.getHandle())).addDevice(newBean);
    }

    private Map<String, DeviceModel> getOldDeviceMap() {
        Map<String,DeviceModel> map = new HashMap<>();
        try{
            DataConfigBean config = projectConfigService.getOldConfigBean();
            List<BoltDeviceInstance> deviceList = config.getDeviceList();
            if(deviceList!=null&&!deviceList.isEmpty()){
                deviceList.forEach(a->{
                    map.put(a.getDeviceCode(),a);
                });
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        return map;
    }

}
