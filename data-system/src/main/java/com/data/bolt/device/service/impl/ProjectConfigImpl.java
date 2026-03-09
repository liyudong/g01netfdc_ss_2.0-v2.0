package com.data.bolt.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.data.common.bean.device.bolt.*;
import com.data.common.utils.StringUtils;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.ICustomerFanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liyudong
 * @version 1.0
 * @description 项目配置文件接口
 * @date 2023/10/11 13:55:40
 */
@Service("ProjectConfigService")
@Slf4j

public class ProjectConfigImpl implements ProjectConfigInf {
    @Autowired
    private ICustomerFanService customerFanService;
    /**
     * 采集仪配置路径
     */
    final String deviceListConfigPath = "config/json_config/collector/data.json";
    final  String deviceListConfigBakPath = "config/json_config/collector/data.json.bak";
    /**
     * 产品信息配置路径
     */
    final String productConfigPath = "config/json_config/product.json5";

    @Override
    public synchronized DataConfigBean getConfigBean() throws IOException {

        //读取配置文件，文件位置固定
        List<String> allLines = Files.readAllLines(Paths.get(deviceListConfigPath), StandardCharsets.UTF_8);
        StringBuilder contentBuffer = new StringBuilder();
        for (String str : allLines) {
            contentBuffer.append(str);
        }
        if (contentBuffer.length() > 0) {

            DataConfig deviceConfig = JSON.parseObject(contentBuffer.toString(), DataConfig.class);
            return DataConfigToDataBean(deviceConfig);


        }
        List<BoltDeviceInstance> deviceList = new ArrayList<>();
        DataConfigBean dataConfigBean = new DataConfigBean();
        dataConfigBean.setDeviceList(deviceList);
        return dataConfigBean;
    }

    @Override
    public synchronized List<BoltDeviceInstance> getProjectConfig(String projectCode) throws IOException {

        return makeDeviceMap().get(projectCode);
    }

    @Override
    public synchronized void saveProjectDeviceConfig(String projectCode, List<BoltDeviceInstance> deviceList) throws Exception {


        Map<String, List<BoltDeviceInstance>> map = makeDeviceMap();
        map.put(projectCode, deviceList);
        List<BoltDeviceInstance> newDeviceList = new ArrayList<>();
        map.forEach((project, list) -> {
            newDeviceList.addAll(list);
        });

        DataConfigBean configBean = new DataConfigBean();
        configBean.setDeviceList(deviceList);
        writeDataConfig(configBean);
    }

    @Override
    public synchronized void removeProjectDeviceConfig(String projectCode) throws Exception {


        Map<String, List<BoltDeviceInstance>> map = makeDeviceMap();
        map.remove(projectCode);
        List<BoltDeviceInstance> deviceList = new ArrayList<>();
        map.forEach((project, list) -> {
            deviceList.addAll(list);
        });
        DataConfigBean configBean = new DataConfigBean();
        configBean.setDeviceList(deviceList);
        writeDataConfig(configBean);


    }

    private synchronized Map<String, List<BoltDeviceInstance>> makeDeviceMap() throws IOException {
        DataConfigBean config = getConfigBean();
        Map<String, List<BoltDeviceInstance>> deviceMap = new HashMap<>();
        if (config != null) {
            List<BoltDeviceInstance> deviceList = config.getDeviceList();
            if (deviceList != null) {
                for (BoltDeviceInstance device : deviceList) {
                    if (deviceMap.get(device.getProjectCode()) != null) {
                        deviceMap.get(device.getProjectCode()).add(device);
                    } else {
                        List<BoltDeviceInstance> list = new ArrayList<>();
                        list.add(device);
                        deviceMap.put(device.getProjectCode(), list);
                    }
                }
            }
        }
        return deviceMap;
    }

    @Override
    public synchronized void writeDataConfig(DataConfigBean configBean) throws Exception {

        DataConfig config = DataBeanTODataConfig(configBean);

        String content = JSON.toJSONString(config, true);

        //先备份旧为文件

        Path oldFile = Path.of(deviceListConfigPath);
        Path newFile = Path.of(deviceListConfigBakPath);
        if(Files.exists(newFile)){
            Files.delete(newFile);
        }

        Files.move(oldFile, newFile);

        Files.writeString(oldFile, content);
    }

    @Override
    public synchronized List<ProductTypeBean> getProductList() throws IOException {
        List<ProductTypeBean> list = new ArrayList<>();


        List<String> allLines = Files.readAllLines(Paths.get(productConfigPath), StandardCharsets.UTF_8);
        StringBuilder stringBuilder = new StringBuilder();
        for (String str : allLines) {
            stringBuilder.append(str);
        }
        JSONObject json = JSON.parseObject(stringBuilder.toString());
        json.forEach((key, value) -> {
            //产品编号都为数字，目前按数字判断
            if (StringUtils.isInteger(key)) {
                ProductTypeBean productType = JSON.parseObject(value.toString(), ProductTypeBean.class);
                productType.setCode(Integer.parseInt(key));
                list.add(productType);
            }
        });
        return list;
    }

    @Override
    public synchronized DataConfig DataBeanTODataConfig(DataConfigBean from) {
        DataConfig dataConfig = new DataConfig();
        List<DeviceConfig> deviceConfigList = new ArrayList<>();
        dataConfig.setDeviceList(deviceConfigList);
        List<BoltDeviceInstance> deviceBeanList = from.getDeviceList();
        for (BoltDeviceInstance bean : deviceBeanList) {
            DeviceConfig config = new DeviceConfig();
            deviceConfigList.add(config);
            config.setId(bean.getId());
            config.setFanId(bean.getFanId());
            config.setFanName(bean.getFanName());
            config.setIp(bean.getIp());
            config.setDeviceCode(bean.getDeviceCode());
            config.setProjectCode(bean.getProjectCode());
            config.setProjectName(bean.getProjectName());
            config.setOldTableName(bean.getOldTableName());
            config.setProjectName(bean.getProjectName());
            config.setTcpType(bean.getTcpType());
            config.setPort(bean.getPort());
            config.setChannelName(bean.getChannelName());
            config.setInterval(bean.getInterval());
            config.setHandleClass(bean.getHandleClass());
            config.setMode(bean.getMode());
            List<ChannelConfigBean> channelList = bean.getChannelList();

            //通道位置数组 //todo
            Integer[] nameArray = new Integer[channelList.size()];
            config.setChlNameList(channelList.stream().map(ChannelConfigBean::getName).collect(Collectors.toList()).toArray(nameArray));


            //通道地址数组
            Integer[] addressArray = new Integer[channelList.size()];
            config.setChlAddressList(channelList.stream().map(ChannelConfigBean::getAddress).collect(Collectors.toList()).toArray(addressArray));
            //初始值列表
            Integer[] initValList = new Integer[channelList.size()];
            config.setChlInitialVal(channelList.stream().map(ChannelConfigBean::getInitial).collect(Collectors.toList()).toArray(initValList));
            //补码列表
            Integer[] shortValList = new Integer[channelList.size()];
            config.setChlShortValue(channelList.stream().map(ChannelConfigBean::getComplementFlag).collect(Collectors.toList()).toArray(shortValList));
            //通道类型
            Integer[] typeList = new Integer[channelList.size()];
            config.setChlType(channelList.stream().map(ChannelConfigBean::getType).collect(Collectors.toList()).toArray(typeList));
            //单位列表
            String[] unitList = new String[channelList.size()];
            config.setChlUnit(channelList.stream().map(ChannelConfigBean::getUnit).collect(Collectors.toList()).toArray(unitList));
            //输入
            Integer[] inList = new Integer[channelList.size()];
            config.setChlDataIn(channelList.stream().map(ChannelConfigBean::getIn).collect(Collectors.toList()).toArray(inList));
            //输出
            Integer[] toList = new Integer[channelList.size()];
            config.setChlDataTo(channelList.stream().map(ChannelConfigBean::getTo).collect(Collectors.toList()).toArray(toList));

        }
        return dataConfig;
    }

    @Override
    public synchronized DataConfigBean DataConfigToDataBean(DataConfig from) {
        DataConfigBean dataBean = new DataConfigBean();
        List<BoltDeviceInstance> deviceBeanList = new ArrayList<>();
        List<DeviceConfig> deviceConfigList = from.getDeviceList();
        for (DeviceConfig deviceConfig : deviceConfigList) {
            BoltDeviceInstance device = new BoltDeviceInstance();
            deviceBeanList.add(device);
            device.setHandleClass(deviceConfig.getHandleClass());
            device.setId(deviceConfig.getId());
            device.setFanId(deviceConfig.getFanId());
            device.setOldTableName(deviceConfig.getOldTableName());
            device.setFanName(deviceConfig.getFanName());
            //设置IP
            device.setIp(deviceConfig.getIp());
            //设置采集仪编号
            device.setDeviceCode(deviceConfig.getDeviceCode());
            //设置项目编码
            device.setProjectCode(deviceConfig.getProjectCode());
            //设置项目名称
            device.setProjectName(deviceConfig.getProjectName());
            //设置通讯类型
            device.setTcpType(deviceConfig.getTcpType());
            //设置端口
            device.setPort(deviceConfig.getPort());
            //设置采集仪名称
            device.setChannelName(deviceConfig.getChannelName());
            //设置采集间隔
            device.setInterval(deviceConfig.getInterval());
            device.setMode(deviceConfig.getMode());
            //读取通道信息，有多个通道
            Integer[] nameList = deviceConfig.getChlNameList();
            //通道地址数组
            Integer[] addressList = deviceConfig.getChlAddressList();
            //初始值列表
            Integer[] initValList = deviceConfig.getChlInitialVal();
            //补码列表
            Integer[] shortValList = deviceConfig.getChlShortValue();
            //通道类型
            Integer[] typeList = deviceConfig.getChlType();
            //单位列表
            String[] unitList = deviceConfig.getChlUnit();
            //输入
            Integer[] inList = deviceConfig.getChlDataIn();
            //输出
            Integer[] toList = deviceConfig.getChlDataTo();

            List<ChannelConfigBean> channelConfigBeanList = new ArrayList<>();
            device.setChannelList(channelConfigBeanList);
            for (int i = 0; i < addressList.length; i++) {
                ChannelConfigBean channelConfigBean = new ChannelConfigBean();
                channelConfigBean.setAddress(addressList[i]);
                channelConfigBean.setInitial(initValList[i]);
                channelConfigBean.setComplementFlag(shortValList[i]);
                channelConfigBean.setType(typeList[i]);
                channelConfigBean.setUnit(unitList[i]);
                channelConfigBean.setIn(inList[i]);
                channelConfigBean.setTo(toList[i]);
                channelConfigBean.setName(nameList[i]);
                channelConfigBeanList.add(channelConfigBean);
            }


        }
        dataBean.setDeviceList(deviceBeanList);
        return dataBean;
    }

    @Override
    public List<FanBean> fanList() {
        List<CustomerFan> list = customerFanService.selectCustomerFanList(new CustomerFan());
        log.info("风机长度为{}",list);
        List<FanBean> fanBeans = new ArrayList<>();
        for(CustomerFan fan:list){
            FanBean fanBean = new FanBean();
            fanBean.setId(fan.getId());
            fanBean.setFanName(fan.getFanName());
            fanBeans.add(fanBean);
        }
        return fanBeans;
    }

    @Override
    public DataConfigBean getOldConfigBean() throws IOException {
        //读取配置文件，文件位置固定
        List<String> allLines = Files.readAllLines(Paths.get(deviceListConfigBakPath), StandardCharsets.UTF_8);
        StringBuilder contentBuffer = new StringBuilder();
        for (String str : allLines) {
            contentBuffer.append(str);
        }
        if (contentBuffer.length() > 0) {

            DataConfig deviceConfig = JSON.parseObject(contentBuffer.toString(), DataConfig.class);
            return DataConfigToDataBean(deviceConfig);


        }
        List<BoltDeviceInstance> deviceList = new ArrayList<>();
        DataConfigBean dataConfigBean = new DataConfigBean();
        dataConfigBean.setDeviceList(deviceList);
        return dataConfigBean;
    }
}
