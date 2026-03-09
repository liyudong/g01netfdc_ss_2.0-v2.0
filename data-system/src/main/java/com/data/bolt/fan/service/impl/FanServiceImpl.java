package com.data.bolt.fan.service.impl;

import com.data.bolt.bean.BoltStatusStatisticBean;
import com.data.bolt.bean.FanExtraData;
import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.device.bean.ChannelStatusBean;
import com.data.bolt.device.service.DeviceService;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.FanServiceInf;
import com.data.bolt.fan.service.ICustomerFanService;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.bean.device.bolt.ConclusionBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.enums.WarnColorEnums;
import com.data.common.handler.db.DbService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机接口实现类
 * @date 2023/10/23 14:04:12
 */
@Service
public class FanServiceImpl implements FanServiceInf {
    @Autowired
    private DbService dbService;
    @Autowired
    private ICustomerProjectService projectService;
    @Autowired
    private ICustomerFanService fanService;
    @Autowired
    private ICustomerProjectService customerProjectService;
    @Value("${fan_project_name}")
    private String defaultProjectName;
    @Resource
    private DeviceService deviceService;
    @Autowired
    private ProjectConfigInf projectConfigService;

    @Override
    public Map<String, Map<String, FanExtraData>> getFanExtraData() {
        //key为项目名称，value为map key=风机名称 value=风机描述结论对象

        Map<String, Map<String, FanExtraData>> finalMap = new HashMap<>();
        //查询所有项目
        List<CustomerProject> projectList = projectService.selectAll();
        for (CustomerProject project : projectList) {


            Map<String, FanExtraData> dataMap = new LinkedHashMap<>();
            String projectName = project.getProName();
            String deviceConclusionTable = projectName + "_法兰盘安全评估结论";
            String unitConclusionTable = projectName + "_机组安全评估结论";
            String baseConclusionTable = projectName + "_基础和塔筒安全评估结论";
            String leafConclusionTable = projectName + "_叶片安全评估结论";

            //查看表是否存在

            Map<String, ConclusionBean> deviceConclusionMap = new HashMap<>();
            if (dbService.exitsTable(deviceConclusionTable)) {
                List<Map<String, Object>> deviceResultList = dbService.executeSql("select * from " + deviceConclusionTable, null, true);
                deviceResultList.forEach(a -> {
                    ConclusionBean bean = new ConclusionBean();
                    bean.setObjectName(a.get("监测对象名称或编号") == null ? "" : a.get("监测对象名称或编号").toString());
                    bean.setDesc(a.get("安全评估结论") == null ? "" : a.get("安全评估结论").toString());
                    bean.setStatus(a.get("警告状态") == null ? "" : a.get("警告状态").toString());
                    deviceConclusionMap.put(bean.getObjectName(), bean);

                });
            }

            Map<String, ConclusionBean> unitMap = new HashMap<>();
            if (dbService.exitsTable(unitConclusionTable)) {
                List<Map<String, Object>> unitList = dbService.executeSql("select * from " + unitConclusionTable, null, true);

                unitList.forEach(a -> {
                    ConclusionBean bean = new ConclusionBean();
                    bean.setObjectName(a.get("监测对象名称或编号") == null ? "" : a.get("监测对象名称或编号").toString());
                    bean.setDesc(a.get("安全评估结论") == null ? "" : a.get("安全评估结论").toString());
                    bean.setStatus(a.get("警告状态") == null ? "" : a.get("警告状态").toString());
                    unitMap.put(bean.getObjectName(), bean);
                });
            }
            Map<String, ConclusionBean> baseMap = new HashMap<>();
            if (dbService.exitsTable(baseConclusionTable)) {
                List<Map<String, Object>> baseList = dbService.executeSql("select * from " + baseConclusionTable, null, true);
                baseList.forEach(a -> {
                    ConclusionBean bean = new ConclusionBean();
                    bean.setObjectName(a.get("监测对象名称或编号") == null ? "" : a.get("监测对象名称或编号").toString());
                    bean.setDesc(a.get("安全评估结论") == null ? "" : a.get("安全评估结论").toString());
                    bean.setStatus(a.get("警告状态") == null ? "" : a.get("警告状态").toString());
                    baseMap.put(bean.getObjectName(), bean);
                });
            }
            Map<String, ConclusionBean> leafMap = new HashMap<>();
            if (dbService.exitsTable(leafConclusionTable)) {
                List<Map<String, Object>> leafList = dbService.executeSql("select * from " + leafConclusionTable, null, true);
                leafList.forEach(a -> {
                    ConclusionBean bean = new ConclusionBean();
                    bean.setObjectName(a.get("监测对象名称或编号") == null ? "" : a.get("监测对象名称或编号").toString());
                    bean.setDesc(a.get("安全评估结论") == null ? "" : a.get("安全评估结论").toString());
                    bean.setStatus(a.get("警告状态") == null ? "" : a.get("警告状态").toString());
                    leafMap.put(bean.getObjectName(), bean);
                });
            }

         //获取当前项目下所有风机
            CustomerFan searchFan = new CustomerFan();
            searchFan.setProId(project.getId());

            List<CustomerFan> fanList = fanService.selectCustomerFanList(searchFan);
            fanList.sort((a,b)->{
                return a.getId().compareTo(b.getId());
            });
            for(CustomerFan fan:fanList){
                FanExtraData fanExtraData = new FanExtraData();
                dataMap.put(fan.getFanName(), fanExtraData);

                fanExtraData.setDeviceConclusion(deviceConclusionMap.get(fan.getFanName())==null? new ConclusionBean():deviceConclusionMap.get(fan.getFanName()));
                fanExtraData.setFanName(fan.getFanName());
                fanExtraData.setBaseConclusion(baseMap.get(fan.getFanName())==null?new ConclusionBean():baseMap.get(fan.getFanName()));
                fanExtraData.setLeafConclusion(leafMap.get(fan.getFanName())==null?new ConclusionBean():leafMap.get(fan.getFanName()));
                fanExtraData.setUnitConclusion(unitMap.get(fan.getFanName())==null?new ConclusionBean():unitMap.get(fan.getFanName()));

            }

            finalMap.put(projectName, dataMap);
        }


        return finalMap;
    }
   @Override
    public List<ChannelStatusBean> getChannelStatus(String tableName, List<ChannelConfigBean> channelList) {
        List<ChannelStatusBean> resultList = new ArrayList();
        List<Map<String, Object>> fanDataList = deviceService.lastTop5Past5Minutes(tableName);


        if (fanDataList != null && !fanDataList.isEmpty()) {
            for (ChannelConfigBean channel : channelList) {
                ChannelStatusBean statusBean = new ChannelStatusBean();
                statusBean.setName(channel.getName()+"");
                statusBean.setId(channel.getAddress().toString());
                statusBean.setBcolor(WarnColorEnums.GREY.getBolt());
                statusBean.setRcolor(WarnColorEnums.GREY.getRgba());
                for (Map<String, Object> map : fanDataList) {
                    Object angle = map.get("通道" + channel.getName() + "均值");
                    if (angle != null) {
                        statusBean.setBcolor(WarnColorEnums.getEnum((Double) angle).getBolt());
                        statusBean.setRcolor(WarnColorEnums.getEnum((Double) angle).getRgba());
                        statusBean.setRnum(String.valueOf(angle));
                        break;
                    }
                }


                resultList.add(statusBean);

            }
        } else {
            //没有去到数据的话，显示为灰色
            for (ChannelConfigBean channel : channelList) {
                ChannelStatusBean statusBean = new ChannelStatusBean();
                statusBean.setName(channel.getName()+"");
                statusBean.setId(channel.getAddress().toString());
                statusBean.setBcolor(WarnColorEnums.GREY.getBolt());
                statusBean.setRcolor(WarnColorEnums.GREY.getRgba());
                resultList.add(statusBean);

            }
        }
        return resultList;
    }
    @Override
    public BoltStatusStatisticBean statisticData(List<ChannelStatusBean> resultList) {
        //最新记录
        BoltStatusStatisticBean statusStatisticBean = new BoltStatusStatisticBean();
        //设置总数
        statusStatisticBean.setTotalCount(resultList.size());
        for (ChannelStatusBean statusBean : resultList) {
            if (statusBean.getBcolor().equals(WarnColorEnums.GREY.getBolt())) {
                statusStatisticBean.setOffCount(statusStatisticBean.getOffCount() + 1);
            }
            if (statusBean.getBcolor().equals(WarnColorEnums.GREEN.getBolt())) {
                statusStatisticBean.setGreenCount(statusStatisticBean.getGreenCount() + 1);
            }
            if (statusBean.getBcolor().equals(WarnColorEnums.RED.getBolt())) {
                statusStatisticBean.setRedCount(statusStatisticBean.getRedCount() + 1);
            }
            if (statusBean.getBcolor().equals(WarnColorEnums.YELLOW.getBolt())) {
                statusStatisticBean.setYellowCount(statusStatisticBean.getYellowCount() + 1);
            }
        }
        return statusStatisticBean;
    }

    /**
     * 统计默认项目下风机，采集仪的统计信息
     * 第一个map,key是风机名称
     * 第二个map key是采集仪名称
     * @return
     */
    @Override
    public Map<String,Map<String, BoltStatusStatisticBean>> statisticByDefaultProject(){
        Map<String,Map<String, BoltStatusStatisticBean>> map = new HashMap<>();

        try{
            //获取所有项目

            List<CustomerProject> allProject = customerProjectService.selectAll();
            Map<String,CustomerProject> nameProjectMap = new HashMap<>();
            for(CustomerProject project:allProject){
                nameProjectMap.put(project.getProName(),project);
            }
            long proId =nameProjectMap.get(defaultProjectName)==null?0:nameProjectMap.get(defaultProjectName).getId();
            //获取所有风机
            CustomerFan customerFan = new CustomerFan();
            customerFan.setProId(proId);
            List<CustomerFan> fanList = fanService.selectCustomerFanList(customerFan);
            fanList.sort((a,b)->{
                return a.getId().compareTo(b.getId());
            });
            Map<Long,CustomerFan> fanMap = new LinkedHashMap<>();
            for(CustomerFan fan:fanList){
                fanMap.put(fan.getId(),fan);
            }

            //获取所有采集仪
            DataConfigBean deviceConfig = projectConfigService.getConfigBean();
            List<BoltDeviceInstance> deviceList = deviceConfig.getDeviceList();
            for(BoltDeviceInstance instance:deviceList){
                long fanId = instance.getFanId();
                if(fanMap.get(fanId)!=null){
                    //查询采集仪的螺栓状态
                    List<ChannelStatusBean> statusBeanList =       getChannelStatus(defaultProjectName+"_"+fanMap.get(fanId).getFanName()+"_"+instance.getChannelName(),instance.getChannelList());
                    BoltStatusStatisticBean statistic = statisticData(statusBeanList);
                    if(map.get(fanMap.get(fanId).getFanName())==null){
                        Map<String, BoltStatusStatisticBean> deviceStatusMap  = new HashMap<>();
                        deviceStatusMap.put(instance.getChannelName(),statistic);
                        map.put(fanMap.get(fanId).getFanName(),deviceStatusMap);
                    }else{
                        Map<String, BoltStatusStatisticBean> deviceStatusMap =map.get(fanMap.get(fanId).getFanName());
                        deviceStatusMap.put(instance.getChannelName(),statistic);

                    }
                }
            }

        }catch (Exception e){
            e.printStackTrace();
        }
        return map;
    }
}
