package com.data.bolt.device.domain;

import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.core.domain.BaseEntity;

import javax.validation.constraints.*;
import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 采集仪对象
 * @date 2023/10/18 09:08:51
 */

public class DeviceBaseBean extends BaseEntity {
    private static final long serialVersionUID = 5377920643532224256L;
    private int tcpType;
    /**
     * 采集仪ip
     */
    @NotBlank(message = "IP不能为空")
    @Pattern( regexp = "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$", message = "无效的IP地址")
    private String ip;
    /**
     * 采集端口
     */
   @NotNull(message = "端口不能为空")
    private Integer port;
    /**
     * 被监测对象名称(格式：某对象_某采集名称)
     */
  @Size(max=50,min=1 ,message="测点名称长度1字符到50字符")
    private String channelName;
    /**
     * 采集间隔
     */
    @Digits(integer = 4,fraction = 0,message = "采集间隔必须是数字,且不能超过4位整数")
    @Min(value = 1, message = "间隔至少大于0")
    @NotNull(message = "采集间隔不能为空")
    private Integer interval;
    /**
     * 子通道列表
     */
    private List<ChannelConfigBean> channelList;
    /**
     * 采集仪编码
     */
    @NotBlank(message = "测点编码不能为空")
    private String deviceCode;
    private String projectName;
    private String projectCode;

    /**
     * 采集仪模式
     */
    private String mode;

    public int getTcpType() {
        return tcpType;
    }

    public void setTcpType(int tcpType) {
        this.tcpType = tcpType;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(Integer interval) {
      this.interval = interval;

    }

    public List<ChannelConfigBean> getChannelList() {
        return channelList;
    }

    public void setChannelList(List<ChannelConfigBean> channelList) {
        this.channelList = channelList;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
    /**
     * 风机ID
     */
    private int fanId;

    public int getFanId() {
        return fanId;
    }

    public void setFanId(int fanId) {
        this.fanId = fanId;
    }

    /**
     * 风机名称
     */
    private String fanName;

    public String getFanName() {
        return fanName;
    }

    public void setFanName(String fanName) {
        this.fanName = fanName;
    }
    private Integer id;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    private Integer[] address;
    private Integer[] name;
    private String[] type;
    private int[] initial;
    private int[] complementFlag;
    private String[] unit;

    public Integer[] getAddress() {
        return address;
    }

    public void setAddress(Integer[] address) {
        this.address = address;
    }

    public Integer[] getName() {
        return name;
    }

    public void setName(Integer[] name) {
        this.name = name;
    }

    public String[] getType() {
        return type;
    }

    public void setType(String[] type) {
        this.type = type;
    }

    public int[] getInitial() {
        return initial;
    }

    public void setInitial(int[] initial) {
        this.initial = initial;
    }

    public int[] getComplementFlag() {
        return complementFlag;
    }

    public void setComplementFlag(int[] complementFlag) {
        this.complementFlag = complementFlag;
    }

    public String[] getUnit() {
        return unit;
    }

    public void setUnit(String[] unit) {
        this.unit = unit;
    }

   private Long projectId;

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    private String oldTableName;

    public String getOldTableName() {
        return oldTableName;
    }

    public void setOldTableName(String oldTableName) {
        this.oldTableName = oldTableName;
    }
    private transient Integer pageSize;
    private transient Integer pageNum;

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

}
