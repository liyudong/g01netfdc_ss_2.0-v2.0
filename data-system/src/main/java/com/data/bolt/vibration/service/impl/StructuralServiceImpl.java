package com.data.bolt.vibration.service.impl;


import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.device.domain.DeviceBaseBean;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.ICustomerFanService;
import com.data.bolt.vibration.bean.StructuralChannelConfigBean;
import com.data.bolt.vibration.bean.StructuralConfigBean;
import com.data.bolt.vibration.bean.StructuralFanConfigBean;
import com.data.bolt.vibration.bean.StructureDeviceConfigBean;
import com.data.bolt.vibration.service.IStructuralService;
import com.data.common.bean.common.OperationResult;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author liyudong
 * @version 1.0
 * @description 结构震动实现
 * @date 2023/10/27 14:10:05
 */
@Service
public class StructuralServiceImpl implements IStructuralService {
    @Value("${structural_Vibration_File}")
    private String configPath = "";
    @Autowired
    private ICustomerFanService fanService;
    @Autowired
    private ICustomerProjectService projectService;
    @Autowired
    private ProjectConfigInf projectConfigService;

    @Override
    public StructuralConfigBean readFromFile() {
        try {
            //首先检查文件是否存在
            Path path = Path.of(new URI(configPath));
            boolean exists = Files.exists(path);
            if (exists) {
                //gb2312读取文件
                List<String> contentList = Files.readAllLines(path, Charset.forName("gb2312"));
                //解析文件
                StructuralConfigBean configBean = new StructuralConfigBean();
                //风机map
                Map<String, StructuralFanConfigBean> fanMap = new HashMap<>();
                //采集仪map
                Map<String, StructureDeviceConfigBean> deviceConfigBeanMap = new HashMap<>();


                if (contentList.size() > 1) {
                    //第一行为项目名称
                    configBean.setProjectName(contentList.get(0));

                    for (int i = 1; i < contentList.size(); i++) {
                        if(StringUtils.isEmpty(contentList.get(i))){
                            continue;
                        }
                        String[] infoGroup = contentList.get(i).split("/");
                        String fanName = infoGroup[0];
                        String nextInfo = infoGroup[1];
                        if (fanMap.get(fanName) == null) {
                            StructuralFanConfigBean fan = new StructuralFanConfigBean();
                            fan.setFanName(infoGroup[0]);
                            fan.setDeviceConfigBeanList(new ArrayList<>());
                            fanMap.put(fan.getFanName(), fan);
                        }
                        StructuralFanConfigBean fan = fanMap.get(fanName);
                        String[] nextInfoGroup = nextInfo.split("\\|");
                        if(nextInfoGroup.length<4){
                            continue;
                        }
                        String deviceName = nextInfoGroup[0];
                        if (deviceConfigBeanMap.get(fanName+deviceName) == null) {

                            StructureDeviceConfigBean device = new StructureDeviceConfigBean();
                            device.setDeviceName(nextInfoGroup[0]);
                            device.setIp(nextInfoGroup[1]);
                            device.setPort(Long.parseLong(nextInfoGroup[2]));
                            deviceConfigBeanMap.put(fanName+deviceName, device);
                            device.setChannelConfigBeanList(new ArrayList<>());
                        }
                        StructureDeviceConfigBean device = deviceConfigBeanMap.get(fanName+deviceName);
                        fan.getDeviceConfigBeanList().add(device);

                        int channelCount = Integer.parseInt(nextInfoGroup[3]);
                        for (int j = 0; j < channelCount; j++) {
                            StructuralChannelConfigBean channelConfigBean = new StructuralChannelConfigBean();
                            channelConfigBean.setChannelName("通道" + (j + 1));
                            channelConfigBean.setAddress((j + 1) + "");
                            channelConfigBean.setChannelNo(j + 1);
                            device.getChannelConfigBeanList().add(channelConfigBean);
                        }


                    }
                }
                List<StructuralFanConfigBean> fanList = new ArrayList<>(fanMap.values());
                configBean.setFanList(fanList);
                return configBean;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public OperationResult<String> synchronizeProject(StructuralConfigBean project) {


        OperationResult<String> validateResult = validate(project);
        if(validateResult.getCode()!=0){
            return validateResult;
        }
        SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
        String code = sf.format(new Date());
        //开始插入项目
        CustomerProject customerProject = new CustomerProject();
        customerProject.setProName(project.getProjectName());
        customerProject.setProCode(code);
        projectService.insertCustomerProject(customerProject);

        Random random = new Random();
        project.getFanList().forEach(a->{
            CustomerFan fan = new CustomerFan();
            fan.setProjectName(project.getProjectName());
            fan.setProId(customerProject.getId());
            fan.setFanName(a.getFanName());
            fan.setFanCode(code);
            fan.setUpdateTime(new Date());
             fanService.insertCustomerFan(fan);

        });


        return OperationResult.success("操作成功");

    }
    private OperationResult<String> validate(StructuralConfigBean project){

        List<CustomerProject> projectList = projectService.selectAll();
        for (CustomerProject pro : projectList) {
            if (pro.getProName().equals(project.getProjectName())) {
                return OperationResult.error("项目名称:[" + project.getProjectName() + "]已经存在");
            }

        }
        Map<String,CustomerFan> fanMap = new HashMap<>();
        List<CustomerFan> fanList = fanService.selectCustomerFanList(new CustomerFan());
        for(CustomerFan fan:fanList){
            fanMap.put(project.getProjectName()+fan.getFanName(),fan);
        }
        List<StructuralFanConfigBean> sFanList = project.getFanList();
        for(StructuralFanConfigBean f:sFanList){
            if(fanMap.get(project.getProjectName()+f.getFanName())!=null){
                return OperationResult.error("风机名称:[" + f.getFanName() + "]已经存在");
            }


        }




        return OperationResult.success("操作成功");
    }
}
