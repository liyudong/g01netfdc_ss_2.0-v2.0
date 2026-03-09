package com.data.bolt.master.domain;

import com.data.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.concurrent.atomic.AtomicBoolean;


/**
 * 记录对象 bolt_init_record
 *
 * @author ruoyi
 * @date 2023-10-20
 */
public class BoltChanelInitRecord extends BaseEntity {
	private static final long serialVersionUID = 1L;

	/** null */
	private Long id;

	/** null */

	private String deviceCode;

	/** null */

	private Long channelAddress;

	/** null */

	private String channelData;

	/** null */

	private String batchId;

	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setDeviceCode(String deviceCode) {
		this.deviceCode = deviceCode;
	}

	public String getDeviceCode() {
		return deviceCode;
	}

	public void setChannelAddress(Long channelAddress) {
		this.channelAddress = channelAddress;
	}

	public Long getChannelAddress() {
		return channelAddress;
	}

	public void setChannelData(String channelData) {
		this.channelData = channelData;
	}

	public String getChannelData() {
		return channelData;
	}

	public void setBatchId(String batchId) {
		this.batchId = batchId;
	}

	public String getBatchId() {
		return batchId;
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
				.append("id", getId())
				.append("deviceCode", getDeviceCode())
				.append("channelAddress", getChannelAddress())
				.append("channelData", getChannelData())
				.append("updateTime", getUpdateTime())
				.append("batchId", getBatchId())
				.toString();
	}

	/**
	 * 假设圈数
	 */
	private int supposeRound;
	/**
	 * 实际圈数
	 */
	private int finalRound;

	public int getSupposeRound() {
		return supposeRound;
	}

	public void setSupposeRound(int supposeRound) {
		this.supposeRound = supposeRound;
	}

	public int getFinalRound() {
		return finalRound;
	}

	public void setFinalRound(int finalRound) {
		this.finalRound = finalRound;
	}

	/**
	 * 圈数标志
	 */
	private AtomicBoolean roundFlag = new AtomicBoolean(true);

	public AtomicBoolean getRoundFlag() {
		return roundFlag;
	}

	public void setRoundFlag(AtomicBoolean roundFlag) {
		this.roundFlag = roundFlag;
	}

	/**
	 * 当前距离
	 */
	private String currentDistance;
	/**
	 *  上值
	 */
	private String beforeVal;

	public String getCurrentDistance() {
		return currentDistance;
	}

	public void setCurrentDistance(String currentDistance) {
		this.currentDistance = currentDistance;
	}

	public String getBeforeVal() {
		return beforeVal;
	}

	public void setBeforeVal(String beforeVal) {
		this.beforeVal = beforeVal;
	}

	private int errorCount = 0;

	public int getErrorCount() {
		return errorCount;
	}

	public void setErrorCount(int errorCount) {
		this.errorCount = errorCount;
	}

	private String errorStartInstance = "0";

	public String getErrorStartInstance() {
		return errorStartInstance;
	}

	public void setErrorStartInstance(String errorStartInstance) {
		this.errorStartInstance = errorStartInstance;
	}

	private String errorStartBeforeVal;

	public String getErrorStartBeforeVal() {
		return errorStartBeforeVal;
	}

	public void setErrorStartBeforeVal(String errorStartBeforeVal) {
		this.errorStartBeforeVal = errorStartBeforeVal;
	}
}
