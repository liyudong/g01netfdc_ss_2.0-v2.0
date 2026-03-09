package com.data;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.ICustomerFanService;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = DataApplication.class)
public class TourApplicationTests {
	@Autowired
	private ICustomerProjectService customerProjectService;
	@Autowired
	private ICustomerFanService customerFanService;
	@Resource
	private ProjectConfigInf projectConfigService;
	@Test
	public void contextLoads() throws IOException, InterruptedException {

	}

	//    @Test
//    public void insertProject(){
//        for(int i=1;i<=100;i++){
//            CustomerProject project = new CustomerProject();
//            project.setProCode(1000+i+"");
//            project.setProName("天山国际创业基地-"+project.getProCode()+"-"+"测试项目");
//            customerProjectService.insertCustomerProject(project);
//        }
//    }
//	@Test
//	public void insertFan() {
//		for (int i = 33; i <= 132; i++) {
//
//			for (int j = 1; j <= 10; j++) {
//				CustomerFan customerFan = new CustomerFan();
//				customerFan.setProId((long) i);
//				customerFan.setFanCode(1000 + j + "");
//				customerFan.setFanName(j + "号风机");
//				customerFanService.insertCustomerFan(customerFan);
//
//			}
//		}
//	}
	@Test
 public void insertDevice() throws Exception {
	 List<CustomerProject> projectList = customerProjectService.selectAll();
	 int seq=1000;
		DataConfigBean config = new DataConfigBean();
		List<BoltDeviceInstance> deviceList = new ArrayList<>();
		config.setDeviceList(deviceList);
	 for(int i=0;i<1;i++){


		 CustomerProject project = projectList.get(i);
		 config.setProjectCode(project.getProCode());
		 CustomerFan customerFan = new CustomerFan();
		 customerFan.setProId(project.getId());
		 List<CustomerFan> fanList = customerFanService.selectCustomerFanList(customerFan);
		 for(int j=0;j<5;j++){
			 CustomerFan innerFan = fanList.get(j);
			 for(int k=1;k<=1;k++){
				 BoltDeviceInstance instance = new BoltDeviceInstance();
				 deviceList.add(instance);
				 List<ChannelConfigBean> channelList  = new ArrayList<>();
				 instance.setDeviceCode(seq+"");
				 instance.setProjectName(project.getProName());
				 instance.setIp("127.0.0.1");
				 instance.setId(seq);
				 instance.setFanId(innerFan.getId());
				 instance.setMode("CLIENT");
				 instance.setInterval(30);
				 instance.setPort(seq);
				 instance.setChannelName("法兰盘-"+seq);
				 instance.setFanName(innerFan.getFanName());
				 instance.setHandleClass("BOLT_HANDLE");
				 instance.setChannelList(channelList);
				 for(int a=1;a<=8;a++){
					 ChannelConfigBean channelConfigBean = new ChannelConfigBean();
					 channelConfigBean.setAddress(a);
					 channelConfigBean.setName(a);
					 channelConfigBean.setType(1001);
					 channelConfigBean.setComplementFlag(0);
					 channelConfigBean.setIn(4);
					 channelConfigBean.setTo(5);
					 channelConfigBean.setUnit("°");
					 channelList.add(channelConfigBean);
				 }
				 seq++;
			 }
			 if(deviceList.size()>10){
				 break;
			 }
		 }

	 }
		projectConfigService.writeDataConfig(config);
 }
}
