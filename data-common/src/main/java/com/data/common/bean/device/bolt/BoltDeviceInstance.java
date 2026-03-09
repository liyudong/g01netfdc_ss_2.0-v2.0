package com.data.common.bean.device.bolt;

import com.data.common.bean.device.DeviceDataBean;
import com.data.common.bean.device.DeviceModel;
import com.data.common.container.CustomizedLinkedHashMap;
import com.data.common.enums.DeviceProductTypeEnum;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 螺栓采集仪对象
 *
 * @author liyudong
 */
@Data
@Slf4j
public class BoltDeviceInstance implements java.io.Serializable, DeviceModel {


	private static final long serialVersionUID = 6962374067018714696L;
	private int tcpType;
	/**
	 * 采集仪ip
	 */


	/**
	 * 采集端口
	 */

	private int port;
	/**
	 * 被监测对象名称(格式：某对象_某采集名称)
	 */

	private String channelName;

	/**
	 * 子通道列表
	 */
	private List<ChannelConfigBean> channelList;
	/**
	 * 采集仪编码
	 */

	private String projectName;
	private String projectCode;
	/**
	 * 采集仪模式
	 */
	private String mode;

	/**
	 * 保留通道数据
	 */

	private transient Map<Long, ChannelConfigBean> channelMap;


	/**
	 * 产品型号map
	 */
	private transient ConcurrentHashMap<Integer, ProductTypeBean> productMap;
	/**
	 * 放入查询命令的队列，外部传入。
	 * 为数据接收模块中队列
	 */
	private transient DelayQueue<DelayRequest<DeviceQueryCmd>> delayQueue;
	/**
	 * 最终结果队列,外部设置,为数据接收模块中队列
	 */

	private transient BlockingQueue<DeviceDataBean> dataQueue;

	/**
	 * 延迟时间
	 */

	private transient long delay = 1000;

	private transient long maxAddress = 0;
	private String ip;
	private String deviceCode;

	private int interval;

	private transient final Object setGatherLock = new Object();
	//收集数据
	private transient final Object collectDataLock = new Object();


	/**
	 * 设置通道数据
	 *
	 * @param address
	 * @param data
	 */

	public void setChannelData(Long address, byte[] data) {
		log.info("setChannelData::address{}", address);
		synchronized (setGatherLock) {
			try {


				if (channelMap.get(address) != null) {
					channelMap.get(address).setGatherFinishedTime(System.currentTimeMillis());
					channelMap.get(address).setGatherData(data);
					channelMap.get(address).setGatherFinishedTime(System.currentTimeMillis());
					log.info("address:={}", channelMap.get(address));
					//判断是否是初始化指令返回的消息
					if (getChannelInitFlag(address)) {
						//需要插入初始化表，组合通道数据
						unionChannelDataAndPutQueue(address, data);
						//返回一次，删除标志一次
						initChannelFlagLinkedHashMap.remove(address);

					}
				}

			}
			catch (Exception e) {
				log.error("setChannelData:data exception{}", e.getMessage());
				e.printStackTrace();
			}
		}

	}

	/**
	 * 启动任务
	 */
	public void task() {

		synchronized (collectDataLock) {

			produceTask();
			log.info("after {}ms,start to collect data {} ", 5, this.deviceCode);
			try {
				collectDataLock.wait(5 * 1000);
			}
			catch (Exception e) {
				e.printStackTrace();
			}

			unionDataAndPutQueue();

		}

	}

	/**
	 * 关闭自身
	 */
	public void closeSelf() {


	}

	/**
	 * 执行指定初始化通道，为空时执行所有通道
	 *
	 * @param address
	 */
	public void executeInitCommand(Long address) {
		try {
			if (address == null) {

				int i = 1;
				for (ChannelConfigBean bean : this.channelList) {
					//  log.info("init:ip={},address={}", this.ip, bean.getAddress());
					i++;
					setChannelInitFlag(bean.getAddress().longValue(), true);
					DeviceProductTypeEnum productTypeEnum = DeviceProductTypeEnum.getType(bean.getType());
					ProductTypeBean product = productMap.get(bean.getType());
					produceBoltOneCmd(ip, product.getCodeRead(), productTypeEnum, bean, i);

				}

			}
			else {

				setChannelInitFlag(address, true);
				//生成采集命令
				DeviceProductTypeEnum productTypeEnum = DeviceProductTypeEnum.getType(channelMap.get(address)
						.getType());
				ProductTypeBean product = productMap.get(channelMap.get(address).getType());
				produceBoltOneCmd(ip, product.getCodeRead(), productTypeEnum, channelMap.get(address), 1);

			}
		}
		catch (Exception e) {
			e.printStackTrace();
		}

	}

	private void unionChannelDataAndPutQueue(Long address, byte[] data) {
		try {
			log.info("--------------------union channel data---------------------------------ip={},address={}", this.ip, address);

			DeviceDataBean deviceDataBean = new DeviceDataBean();
			ChannelConfigBean channelConfigBean = new ChannelConfigBean();
			channelConfigBean.setAddress(address.intValue());
			channelConfigBean.setGatherData(data);
			channelConfigBean.setGatherTime(System.currentTimeMillis());
			channelConfigBean.setDeviceCode(this.deviceCode);
			channelConfigBean.setComplementFlag(channelMap.get(address).getComplementFlag());
			channelConfigBean.setIp(this.ip);
			channelConfigBean.setType(channelMap.get(address).getType());

			deviceDataBean.setIp(this.getIp());
			deviceDataBean.setGatherEndTime(System.currentTimeMillis());
			deviceDataBean.setTargetObj(channelConfigBean);

			dataQueue.add(deviceDataBean);
		}
		catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * 组合数据
	 */
	private void unionDataAndPutQueue() {



		try {


			DeviceDataBean deviceDataBean = new DeviceDataBean();
			deviceDataBean.setGatherStartTime(System.currentTimeMillis());
			//复制当前设备数据
			List<ChannelConfigBean> innneChanneList = new ArrayList<>();
			BoltDeviceInstance bean = new BoltDeviceInstance();
			//设备编码
			bean.setDeviceCode(this.getDeviceCode());
			//采集IP
			bean.setIp(this.getIp());
			//采集时间
			bean.setGatherEndTime(System.currentTimeMillis());
			//通道列表
			bean.setChannelList(innneChanneList);

			//通道名称
			bean.setChannelName(this.getChannelName());
			//风机名称
			bean.setFanName(this.fanName);
			//处理工程名称
			bean.setProjectName(this.getProjectName());
			//风机ID
			bean.setFanId(this.getFanId());

			//处理类
			bean.setHandleClass(this.getHandleClass());


			deviceDataBean.setTargetObj(bean);
			deviceDataBean.setIp(this.getIp());
			deviceDataBean.setDeviceCode(this.deviceCode);
			this.channelList.forEach(a -> {


				ChannelConfigBean channelConfigBean = new ChannelConfigBean();
				//地址信息
				channelConfigBean.setAddress(a.getAddress());
				channelConfigBean.setName(a.getName());
				channelConfigBean.setGatherData(a.getGatherData());
				channelConfigBean.setComplementFlag(a.getComplementFlag());
				channelConfigBean.setIp(this.getIp());
				channelConfigBean.setDeviceCode(this.getDeviceCode());
				channelConfigBean.setGatherTime(a.getGatherTime());
				channelConfigBean.setGatherFinishedTime(a.getGatherFinishedTime());
				innneChanneList.add(channelConfigBean);
				//记录发送和响应耗费的时长
				log.info("performance(channel cost):deviceCode={},address={},cost time={}", deviceCode, a.getAddress(), channelConfigBean.getGatherFinishedTime() - channelConfigBean.getGatherTime());

			});


			dataQueue.add(deviceDataBean);
			resetChannelData();

		}
		catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * 重置数据
	 */
	private void resetChannelData() {
		this.channelList.forEach(a -> {
			a.setResData(null);
			a.setGatherTime(0);
			a.setGatherData(null);
			a.setGatherFinishedTime(0);
		});
	}


	private void produceTask() {
		try {
			log.info("start to task {}", this.getIp());


			List<ChannelConfigBean> channelList = this.getChannelList();
			if (!channelList.isEmpty()) {
				channelList.sort((a, b) -> {
					if (a.getAddress() != null && b.getAddress() != null) {
						return a.getAddress().compareTo(b.getAddress());
					}
					return 0;
				});
				long now = System.currentTimeMillis();
				for (int i = 0; i < channelList.size(); i++) {
					DeviceProductTypeEnum productTypeEnum = DeviceProductTypeEnum.getType(channelList.get(i).getType());
					if (productTypeEnum != null) {
						ProductTypeBean product = productMap.get(channelList.get(i).getType());
						switch (productTypeEnum) {
						case BOLT:
							produceBoltOneCmd(ip, product.getCodeRead(), productTypeEnum, channelList.get(i), now+i*delay);
							break;
						default:
							break;
						}
					}
					else {
						log.error("find produce type fail{}", channelList.get(i).getType());
					}

				}

			}
		}
		catch (Exception e) {
			e.printStackTrace();
		}

	}

	private void produceBoltOneCmd(String ip, String cmd, DeviceProductTypeEnum productTypeEnum, ChannelConfigBean channel, long sendTime) {
		DeviceQueryCmd deviceQueryCmd = new DeviceQueryCmd();
		//设置IP
		deviceQueryCmd.setIp(ip);
		//设置类型
		deviceQueryCmd.setType(productTypeEnum);
		//设置命令
		deviceQueryCmd.setCmd(cmd);
		//设置地址
		deviceQueryCmd.setAddress(channel.getAddress());
		deviceQueryCmd.setHandle(this.getHandle());
		deviceQueryCmd.setSendTime(sendTime);
		deviceQueryCmd.setDevice(this);
		DelayRequest<DeviceQueryCmd> delayRequest = new DelayRequest<DeviceQueryCmd>(deviceQueryCmd, sendTime);
		//设置通道采集时间
		channel.setGatherTime(sendTime);
		delayQueue.add(delayRequest);
	}

	/**
	 * 处理类
	 */
	private String handleClass;
	private long gatherStartTime;
	private long gatherEndTime;
	private transient int id;
	private long fanId;


	/**
	 * 基准批次ID
	 */
	private transient String batchId;

	@Override
	public String toString() {
		return "DeviceConfigBean{" +
				"tcpType=" + tcpType +
				", ip='" + this.getIp() + '\'' +
				", port=" + port +
				", channelName='" + channelName + '\'' +
				", interval=" + interval +
				", channelList=" + channelList +
				", deviceCode='" + deviceCode + '\'' +
				", projectName='" + projectName + '\'' +
				", projectCode='" + projectCode + '\'' +
				", mode='" + mode + '\'' +
				", channelMap=" + channelMap +


				", productMap=" + productMap +
				", delayQueue=" + delayQueue +
				", dataQueue=" + dataQueue +
				", delay=" + delay +
				", handleClass='" + handleClass + '\'' +
				", gatherStartTime=" + gatherStartTime +
				", gatherEndTime=" + gatherEndTime +
				", id=" + id +
				", fanId=" + fanId +

				", batchId='" + batchId + '\'' +
				'}';
	}

	//存放某个地址是否需要设置初始化
	private transient CustomizedLinkedHashMap<Long, Boolean> initChannelFlagLinkedHashMap = null;

	private transient final Object initChannelLock = new Object();

	/**
	 * 设置通道是否初始化
	 *
	 * @param address
	 * @param flag
	 */
	private void setChannelInitFlag(long address, boolean flag) {
		synchronized (initChannelLock) {
			initChannelFlagLinkedHashMap.put(address, flag);
		}
	}

	private boolean getChannelInitFlag(long address) {
		// log.info("init getChannelInitFlag:{}", address);
		synchronized (initChannelLock) {
			Boolean flag = initChannelFlagLinkedHashMap.get(address);
			if (flag == null) {
				return false;
			}
			if (flag) {
				return true;
			}
		}
		return false;
	}


	@Override
	public String getHandle() {
		return this.handleClass;
	}

	@Override
	public String getDeviceMode() {
		return this.mode;
	}

	@Override
	public String ip() {
		return this.ip;
	}

	@Override
	public int port() {
		return this.port;
	}

	@Override
	public String mode() {
		return this.mode;
	}

	@Override
	public String name() {
		return this.channelName;
	}

	@Override
	public int channelCount() {
		return this.getChannelList().size();
	}


	private String oldTableName;
	private transient AtomicBoolean connectState = new AtomicBoolean(false);
	private String fanName;

}
