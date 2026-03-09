package com.data.process.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.data.DataDbGlobal;
import com.data.bolt.device.service.DeviceService;
import com.data.bolt.master.domain.BoltChanelInitRecord;
import com.data.common.bean.common.SqlParamBean;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.utils.DateTimeUtil;
import com.data.common.utils.StringUtils;
import com.data.process.ProcessServiceInf;
import com.zcdz.connector.vertx.utils.ByteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.stream.Collectors;

/**
 * @author liyudong
 * @version 1.0
 * @description 螺栓数据入库处理
 * 建表和插入都按照螺栓的通道号进行排序
 * @date 2023/10/17 07:55:21
 */
@Service("BoltProcessDataService")
@Slf4j
public class BoltProcessDataServiceImpl implements ProcessServiceInf {
	@Autowired
	private SqlSessionFactory sqlSessionFactory;
	@Autowired
	private DeviceService deviceService;
	//最大误差
	private BigDecimal maxDeviation = new BigDecimal(10);
	private final  int errorMaxCount = 3;
	private final String[] fieldsDesc = new String[] {"正向最大值", "有效值", "均值", "主频率值", "负向最大值"};

	@Override
	public <T> void createTable(T bean) {


		boolean exitFlag = deviceService.exitsTable((BoltDeviceInstance) bean);
		//不存在
		if (!exitFlag) {
			BoltDeviceInstance deviceConfigBean = (BoltDeviceInstance) bean;
			deviceConfigBean.getChannelList().sort((a, b) -> {
				return a.getName().compareTo(b.getName());
			});
			StringBuilder sb = new StringBuilder();
			String tableName = deviceService.getTableName(deviceConfigBean);

			sb.append("CREATE TABLE [dbo].").append(tableName).append(" \n");
			sb.append("( \n");
			//固定时间字段
			sb.append(createField("时间", "varchar", 19, true, null)).append(",");

			//创建正向最大值字段
			createGroup(deviceConfigBean.getChannelList(), fieldsDesc[0], sb, false);
			//有效值
			createGroup(deviceConfigBean.getChannelList(), fieldsDesc[1], sb, false);
			//均值
			createGroup(deviceConfigBean.getChannelList(), fieldsDesc[2], sb, false);
			//主频率值
			createGroup(deviceConfigBean.getChannelList(), fieldsDesc[3], sb, false);
			//负向最大值
			createGroup(deviceConfigBean.getChannelList(), fieldsDesc[4], sb, true);
			sb.append(")");


			log.info("建表语句为{}", sb.toString());
			executeSql(sb.toString(), null, false);
			DataDbGlobal.tableExitMap.put(tableName, true);

		}

	}

	@Override
	public <T> void insertRecord(T bean) {

		long gatherEndTime = ((BoltDeviceInstance) bean).getGatherEndTime();

		//此表时间字段
		String time = DateTimeUtil.dateStrByAssign(new Date((gatherEndTime)), null);
		List<SqlParamBean> paramBeanList = new ArrayList<>();
		SqlParamBean timeSqlParamBean = new SqlParamBean();
		timeSqlParamBean.setValue(time);
		timeSqlParamBean.setType("varchar");
		paramBeanList.add(timeSqlParamBean);
		List<ChannelConfigBean> channelList = ((BoltDeviceInstance) bean).getChannelList();
		//按通道位置号进行排序
		channelList.sort((a, b) -> {
			return a.getName().compareTo(b.getName());
		});
		//添加峰值
		addChannelParamValue(channelList, paramBeanList, fieldsDesc[0]);
		//有效值
		addChannelParamValue(channelList, paramBeanList, fieldsDesc[1]);
		//均值
		addChannelParamValue(channelList, paramBeanList, fieldsDesc[2]);
		//主频率值
		addChannelParamValue(channelList, paramBeanList, fieldsDesc[3]);
		//负向最大值
		addChannelParamValue(channelList, paramBeanList, fieldsDesc[4]);
		String tableName = deviceService.getTableName(((BoltDeviceInstance) bean));

		StringBuilder sb = new StringBuilder();
		sb.append("insert into ").append(tableName).append(" values").append("(");
		for (int i = 0; i < paramBeanList.size(); i++) {
			if (i == paramBeanList.size() - 1) {
				sb.append("?");
			}
			else {
				sb.append("?").append(",");
			}

		}
		sb.append(")");
		log.info("sql={}", sb.toString());
		executeSql(sb.toString(), paramBeanList, false);

	}

	/**
	 * 添加通道值
	 *
	 * @param channelList
	 * @param paramBeanList
	 * @param desc
	 */
	private void addChannelParamValue(List<ChannelConfigBean> channelList, List<SqlParamBean> paramBeanList, String desc) {


		for (int i = 0; i < channelList.size(); i++) {
			SqlParamBean sqlParamBean = new SqlParamBean();
			sqlParamBean.setType("double");
			if (desc.equals("有效值")) {
				sqlParamBean.setValue(channelList.get(i).getOriginResData());
			}
			else {
				sqlParamBean.setValue(channelList.get(i).getResData());
			}

			paramBeanList.add(sqlParamBean);
		}
	}


	@Override
	public String createField(String fieldName, String fieldType, Integer size, boolean isNull, String defaultValue) {

		StringBuilder sb = new StringBuilder();
		sb.append("\n");
		sb.append("[");
		sb.append(fieldName);
		sb.append("]");
		sb.append(" ");
		sb.append(fieldType);
		if (size != null) {
			sb.append("(").append(size).append(")");
		}
		sb.append(" ");
		if (isNull) {
			sb.append("NULL");
		}
		else {
			sb.append("NOT NULL");
		}
		sb.append(" ");
		if (!StringUtils.isEmpty(defaultValue)) {
			sb.append("DEFAULT ((").append(defaultValue).append("))");
		}

		return sb.toString();
	}

	private void createGroup(List<ChannelConfigBean> channelConfigBeanList, String desc, StringBuilder sb, boolean lastFlag) {


		for (int i = 0; i < channelConfigBeanList.size(); i++) {
			//按位置处理
			String fieldName = "通道" + channelConfigBeanList.get(i).getName() + desc;
			if (i != channelConfigBeanList.size() - 1) {
				sb.append(createField(fieldName, "float", 53, true, "0")).append(",");
			}
			else if (lastFlag) {
				sb.append(createField(fieldName, "float", 53, true, "0"));
			}
			else {
				sb.append(createField(fieldName, "float", 53, true, "0")).append(",");
			}

		}

	}

	/**
	 * @param sql
	 * @param paramsList
	 * @param isReturn
	 * @return
	 */
	//todo
	@Override
	public Map<Integer, Object> executeSql(String sql, List<SqlParamBean> paramsList, boolean isReturn) {
		log.info("sql={},paramsList={}", sql, paramsList);
		Map<Integer, Object> resultMap = new HashMap<>();
		try (SqlSession session = sqlSessionFactory.openSession(); Connection con = session.getConnection();) {


			try (PreparedStatement statement = con.prepareStatement(sql)) {
				if (paramsList != null && !paramsList.isEmpty()) {
					for (int i = 0; i < paramsList.size(); i++) {
						if (paramsList.get(i).getType().equals("varchar")) {

							statement.setString(i + 1, paramsList.get(i).getValue() == null ? "" : paramsList.get(i)
									.getValue().toString());
						}
						if (paramsList.get(i).getType().equals("double")) {
							if (paramsList.get(i).getValue() == null) {

								statement.setNull(i + 1, Types.DOUBLE);
							}
							else {

								BigDecimal value = (BigDecimal) (paramsList.get(i).getValue());
								statement.setBigDecimal(i + 1, value);
							}

						}
						if (paramsList.get(i).getType().equals("long")) {
							if (paramsList.get(i).getValue() == null) {
								statement.setNull(i + 1, Types.BIGINT);
							}
							else {
								statement.setLong(i + 1, (Long) paramsList.get(i).getValue());
							}

						}

					}
				}
				if (isReturn) {
					try (ResultSet rs = statement.executeQuery()) {
						int seq = 1;
						while (rs.next()) {
							resultMap.put(seq, rs.getObject(seq));
							seq++;
						}
					}
				}
				else {
					statement.executeUpdate();
					con.commit();
				}

			}

		}
		catch (Exception e) {
			log.error("error:", e);

		}
		return resultMap;
	}


	@Override
	public <T> void insertLogicData(T bean) {

		try {
			BoltDeviceInstance deviceData = (BoltDeviceInstance) bean;
			log.info("data: insert-db -{},{},", JSON.toJSONString(deviceData), deviceData.getIp());

			//设置原始值和实际值
			for (ChannelConfigBean chl : deviceData.getChannelList()) {
				//处理每个通道数据
				if (chl.getAddress() != null) {
					chl.setDeviceCode(deviceData.getDeviceCode());
					handleChannelData(chl, deviceData);
				}

			}
			//开始插入数据,首先查看表是否存在
			boolean exitFlag = deviceService.exitsTable((BoltDeviceInstance) bean);
			if (exitFlag) {
				//查看表中的字段是否一致
				if (compareCurrentInstanceAndOldTable((BoltDeviceInstance) bean)) {
					insertRecord(deviceData);
				}
				else {
					log.info("{},rename oldTable ,because fields not same", ((BoltDeviceInstance) bean).getIp());
					//重命名旧表
					backUpOldTableName(deviceData);
					createTable(deviceData);
					insertRecord(deviceData);
				}

			}
			else {
				log.info("{} create table,because table not exit", ((BoltDeviceInstance) bean).getIp());
				createTable(deviceData);
				insertRecord(deviceData);
			}

		}
		catch (Exception e) {

			e.printStackTrace();
		}

	}


	@Override
	public void insertSingleChannelInitData(ChannelConfigBean channelConfigBean) {
		log.info("insert init channel val={}", channelConfigBean.getResData());
		channelConfigBean.setResData(convertGatherDataToBigDecimal(channelConfigBean));
		BoltChanelInitRecord record = new BoltChanelInitRecord();
		//设置地址
		record.setChannelAddress(channelConfigBean.getAddress() == null ? null : (long) channelConfigBean.getAddress());
		//设置第一个值
		record.setChannelData(channelConfigBean.getResData() == null ? "" : channelConfigBean.getResData().toString());
		//设置设备编码
		record.setDeviceCode(channelConfigBean.getDeviceCode());
		//设置更新时间
		record.setUpdateTime(new Date());
		//设置当前距离
		record.setCurrentDistance("0");
		//设置为当前值
		record.setBeforeVal(record.getChannelData());

		DataDbGlobal.dataQueue.add(record);
		if (DataDbGlobal.channelInitRecordMap.get(channelConfigBean.getDeviceCode()) != null) {
			DataDbGlobal.channelInitRecordMap.get(channelConfigBean.getDeviceCode())
					.put(record.getChannelAddress(), record);
		}
		else {
			Map<Long, BoltChanelInitRecord> channelInitMap = new HashMap<>();
			DataDbGlobal.channelInitRecordMap.put(channelConfigBean.getDeviceCode(), channelInitMap);
			DataDbGlobal.channelInitRecordMap.get(channelConfigBean.getDeviceCode())
					.put(record.getChannelAddress(), record);
		}

	}

	private BigDecimal convertGatherDataToBigDecimal(ChannelConfigBean chl) {
		if (chl.getGatherData() == null) {
			return null;
		}

		String resCodeData = ByteUtil.toString(chl.getGatherData());


		int dataIn = 4 * 2 - 2;
		int dataTo = 5 * 2;
		// 8、把数据位转成10进制
		String subData = StrUtil.sub(resCodeData, dataIn, dataTo);
		if (StrUtil.isBlank(subData)) {
			subData = "0";
		}
		BigInteger bigInt10 = new BigInteger(subData, 16);
		BigDecimal result16 = new BigDecimal(bigInt10);
		// 9、获取通道对应的产品计算公式
		if (chl.getComplementFlag() == 1) {
			// 该通道有符号数据时，取补码，转换负值
			result16 = BigDecimal.valueOf(bigInt10.shortValue());
		}
		log.info("ip:{},address:{},oriVal={}", chl.getIp(), chl.getAddress(), result16);
		BigDecimal result = result16.divide(new BigDecimal(100), 6, 7).setScale(2, RoundingMode.CEILING);
		//如果原始值大于360，认为无效
		if (result.compareTo(new BigDecimal("360")) > 0) {
			log.error("oriVal>360,{}", result);
			return null;
		}
		log.info("oriVal:finalVal:{},{},{}", chl.getDeviceCode(), chl.getAddress(), result);
		return result;
	}


	/**
	 * 空值处理
	 *
	 * @param chl
	 * @return
	 */
	private BigDecimal getFirstNotNullValueAndPutNull(ChannelConfigBean chl, String deviceCode) {

		ChannelConfigBean cacheChannel = getCacheChannel(chl, deviceCode);
		BigDecimal newValue = cacheChannel.getValueFromDeque();
		log.info("new value={}", newValue);
		return newValue;
	}

	private void putCurrentValToCache(ChannelConfigBean chl, String deviceCode) {
		ChannelConfigBean cacheChannel = getCacheChannel(chl, deviceCode);
		log.info("cache elements ={}", cacheChannel.displayQueueContent());
		//放入原始值
		cacheChannel.addArrayDeque(chl.getOriginResData());
	}

	private ChannelConfigBean getCacheChannel(ChannelConfigBean chl, String deviceCode) {
		//获取此采集仪 的缓存
		Map<Long, ChannelConfigBean> channelDataCacheMap = DataDbGlobal.boltChannelMap.get(deviceCode);
		if (channelDataCacheMap == null) {
			//如果为空，重新建立
			Map<Long, ChannelConfigBean> innerMap = new HashMap<>();
			ChannelConfigBean innerChannel = new ChannelConfigBean();
			innerChannel.setAddress(chl.getAddress());
			innerMap.put((long) chl.getAddress(), innerChannel);

			DataDbGlobal.boltChannelMap.put(deviceCode, innerMap);

		}
		else {
			//如果不为空，获取
			Map<Long, ChannelConfigBean> innerMap = DataDbGlobal.boltChannelMap.get(deviceCode);

			if (innerMap.get((long) chl.getAddress()) == null) {
				//如果对应通道为空，重新建立
				ChannelConfigBean innerChannel = new ChannelConfigBean();
				innerChannel.setAddress(chl.getAddress());
				innerMap.put((long) chl.getAddress(), innerChannel);

			}
		}

		return DataDbGlobal.boltChannelMap.get(deviceCode).get((long) chl.getAddress());

	}

	@Override
	public void handleChannelData(ChannelConfigBean chl, BoltDeviceInstance deviceData) {

		BoltChanelInitRecord initFirstRecord = getInitFirstRecord(chl);
		if (initFirstRecord == null) {
			log.error("this channel address={},deviceCode={} has not init or not response ,return!", chl.getAddress(), chl.getDeviceCode());
			return;
		}
		log.info("start to  insert ip={} address={} data", chl.getIp(), chl.getAddress());
		//获取当前值，无则返回null
		 BigDecimal val = convertGatherDataToBigDecimal(chl);

		if(val!=null){
			//设置原始值;toString 防止原始值后面被修改
			chl.setOriginResData(new BigDecimal(val.toString()));
		}

		if(val==null){
			//获取非空值仅仅用户设置计算值距离和上值
			val = getFirstNotNullValueAndPutNull(chl, deviceData.getDeviceCode());
		}
		//修改后原始值后还为空，则直接返回，计算值也为空
		if(val==null){
			return ;
		}
        log.info("val={}",val);
         //代码运行到这里，原始值肯定不为空
		//当初始上值为空时，设置当前值为上值
		if(initFirstRecord.getBeforeVal()==null){
			initFirstRecord.setBeforeVal(val.toString());
		}
		//上值
		BigDecimal beforeValBigdecimal = new BigDecimal(initFirstRecord.getBeforeVal());
		//当前距离

		String judgeDistance =  calculateDistance(beforeValBigdecimal, val.toString());
		log.info("judgeDistance={}",judgeDistance);
		//关于错误值的处理
		ChannelConfigBean cacheChannel = getCacheChannel(chl, deviceData.getDeviceCode());
		//设置上值逻辑
		if(new BigDecimal(judgeDistance).abs().compareTo(maxDeviation)>=0){
			log.info("{} more than maxDeviation:{}",judgeDistance,maxDeviation);
			if(cacheChannel.getErrorQueue().size()>=errorMaxCount){
				//计算累计距离
				BigDecimal errorDistance = calculateErrorThreeTimesDistance(cacheChannel, initFirstRecord);
				//修改实际累计距离
				String historyDistance = initFirstRecord.getCurrentDistance()==null?"0":initFirstRecord.getCurrentDistance();
				//设置当前累计距离
				initFirstRecord.setCurrentDistance(new BigDecimal(historyDistance).add(errorDistance).toString());
				//设置上值
				beforeValBigdecimal = cacheChannel.getErrorQueue().getLast();
				//错误次数清空
				cacheChannel.getErrorQueue().clear();
				log.info("error queue clear and set before={}",beforeValBigdecimal);
			}else{
				cacheChannel.getErrorQueue().add(val);
				//修改当前值还是上次的值
				val = beforeValBigdecimal;
				log.info("modify val to {}",val);

			}

		}else{
			log.info("clear error queue");
			//错误次数清空
			cacheChannel.getErrorQueue().clear();


		}
		String thisTimeDistance = calculateDistance(beforeValBigdecimal, val.toString());
		log.info("thisTimeDistance={},before={},val={}",thisTimeDistance,beforeValBigdecimal,val);
		String accumulateDistance = initFirstRecord.getCurrentDistance() == null ? "0" : initFirstRecord.getCurrentDistance();
		String finalDistance = new BigDecimal(accumulateDistance).add(new BigDecimal(thisTimeDistance))
				.setScale(2, RoundingMode.HALF_UP).toString();

		//设置上值
		initFirstRecord.setBeforeVal(val.toString());
		//设置累计距离
		initFirstRecord.setCurrentDistance(finalDistance);
		//设置通道计算值
		chl.setResData(new BigDecimal(finalDistance).abs());
		 //当前值放入了缓存
		putCurrentValToCache(chl, deviceData.getDeviceCode());
		 //更新通道缓存记录
		DataDbGlobal.dataQueue.add(initFirstRecord);
	}

	private BigDecimal calculateErrorThreeTimesDistance(ChannelConfigBean cacheChannel,BoltChanelInitRecord initFirstRecord){
		BigDecimal beforeVal = new BigDecimal(initFirstRecord.getBeforeVal()) ;
		BigDecimal errorDistance = new BigDecimal(0);
		List<BigDecimal> errorList = cacheChannel.getErrorQueue().stream().collect(Collectors.toList());
		for(int i=0;i<errorList.size();i++){
			BigDecimal currentVal = errorList.get(i);
			errorDistance = errorDistance.add(new BigDecimal(calculateDistance(beforeVal, currentVal.toString())))	 ;
			beforeVal = currentVal;
		}
		return errorDistance;
	}

	@Override
	public Map<String, String> oldTableFieldsMap(String table) {
		table = table.replaceAll("\\[|\\]", "");
		String sql = "SELECT COLUMN_NAME, DATA_TYPE\n"
				+ "FROM INFORMATION_SCHEMA.COLUMNS\n"
				+ "WHERE TABLE_NAME = '" + table + "';";
		List<Map<String, Object>> resultList = deviceService.executeSql(sql, null);
		Map<String, String> fieldsMap = new HashMap<>();
		resultList.forEach(a -> {
			fieldsMap.put(a.get("COLUMN_NAME").toString(), a.get("DATA_TYPE").toString());
		});
		return fieldsMap;
	}

	@Override
	public Map<String, String> newTableFiledMap(BoltDeviceInstance deviceData) {
		List<ChannelConfigBean> channelList = deviceData.getChannelList();
		Map<String, String> fieldsMap = new HashMap<>();
		for (ChannelConfigBean bean : channelList) {
			fieldsMap.put("通道" + bean.getName() + fieldsDesc[0], "float");
			fieldsMap.put("通道" + bean.getName() + fieldsDesc[1], "float");
			fieldsMap.put("通道" + bean.getName() + fieldsDesc[2], "float");
			fieldsMap.put("通道" + bean.getName() + fieldsDesc[3], "float");
			fieldsMap.put("通道" + bean.getName() + fieldsDesc[4], "float");
		}
		fieldsMap.put("时间", "varchar");
		return fieldsMap;
	}

	@Override
	public boolean compareCurrentInstanceAndOldTable(BoltDeviceInstance deviceData) {
		String tableName = deviceService.getTableName(deviceData);
		Map<String, String> oldFiedMap = this.oldTableFieldsMap(tableName);
		Map<String, String> newFieldMap = this.newTableFiledMap(deviceData);
		if (!newFieldMap.keySet().equals(oldFiedMap.keySet())) {
			return false;
		}
		return true;
	}

	@Override
	public void backUpOldTableName(BoltDeviceInstance oldDevice) {
		String tableName = deviceService.getTableName(oldDevice);
		tableName = tableName.replaceAll("\\[|\\]", "");
		SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
		String dateStr = sf.format(new Date());
		String sql = "EXEC sp_rename '" + tableName + "' ,'" + tableName + "_" + dateStr + "' ";
		deviceService.executeSqlNoReturn(sql, null);
	}

	/**
	 * 计算距离
	 * @param initRecord 初始值
	 * @param val 现值
	 * @return
	 */
	private String calculateDistance(final BigDecimal beforeVal, String val) {
		BigDecimal currentValBigDecimal = new BigDecimal(val);


		BigDecimal endRange;
		// 现值和上值距离
		BigDecimal numDistance = currentValBigDecimal.subtract(beforeVal).setScale(2, RoundingMode.HALF_UP);
		//上值在0-180范围
		if (beforeVal.compareTo(new BigDecimal("180")) <= 0) {
			//计算一个范围，看现值在哪里
			endRange = beforeVal.add(new BigDecimal("180"));
			if (currentValBigDecimal.compareTo(beforeVal) >= 0 && currentValBigDecimal.compareTo(endRange) <= 0 || currentValBigDecimal.compareTo(new BigDecimal("0")) >= 0 && currentValBigDecimal.compareTo(beforeVal) <= 0) {
				return numDistance.toString();
			}
			else {
				BigDecimal specialDistance = new BigDecimal("360").subtract(currentValBigDecimal).add(beforeVal)
						.setScale(2, RoundingMode.HALF_UP);

				return new BigDecimal(0).subtract(specialDistance).toString();
			}
		}
		else {
			endRange = beforeVal.subtract(new BigDecimal("180"));
			if (currentValBigDecimal.compareTo(beforeVal) <= 0 && currentValBigDecimal.compareTo(endRange) >= 0 || currentValBigDecimal.compareTo(beforeVal) >= 0 && currentValBigDecimal.compareTo(new BigDecimal("360")) <= 0) {
				return numDistance.toString();
			}
			else {

				return new BigDecimal("360").subtract(beforeVal).add(currentValBigDecimal)
						.setScale(2, RoundingMode.HALF_UP).toString();

			}
		}

	}

	/**
	 * 获取初始的第一个值
	 * @param chl
	 * @return
	 */
	private BoltChanelInitRecord getInitFirstRecord(ChannelConfigBean chl) {
		//初始值定义
		BoltChanelInitRecord initFirstRecord;
		//此采集仪都没有初始化过
		if (DataDbGlobal.channelInitRecordMap.get(chl.getDeviceCode()) == null) {
			log.info("deviceCode={},ip={},initFirstRecord is empty", chl.getDeviceCode(), chl.getIp());
			//插入初始值
			insertSingleChannelInitData(chl);
		}
		else {
			initFirstRecord = DataDbGlobal.channelInitRecordMap.get(chl.getDeviceCode()).get((long) chl.getAddress());
			//此通道无初始化值
			if (initFirstRecord == null || StringUtils.isEmpty(initFirstRecord.getChannelData())) {
				//插入初始值
				insertSingleChannelInitData(chl);
			}
		}
		//最后获取最终初始记录
		initFirstRecord = DataDbGlobal.channelInitRecordMap.get(chl.getDeviceCode()).get((long) chl.getAddress());

		//如果没有初始记录，或者当前初始值为空字符串，返回
		if (initFirstRecord == null || StringUtils.isEmpty(initFirstRecord.getChannelData())) {
			log.error("error:ip={},address={} init-data is empty ", chl.getIp(), chl.getAddress());
			return null;
		}
		return initFirstRecord;
	}
}
