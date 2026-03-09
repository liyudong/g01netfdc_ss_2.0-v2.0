package com.data.bolt.fan.domain;

import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.beans.Transient;
import java.util.ArrayList;
import java.util.List;


/**
 * 风机对象 customer_fan
 *
 * @author ruoyi
 * @date 2023-10-13
 */
public class CustomerFan extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 项目ID
     */
    @NotNull(message = "项目名称不能为空")
    private Long proId;

    /**
     * 风机名称
     */
    @Size(max = 255, min = 1, message = "风机名称不能为空且不大于255字符")
    private String fanName;

    /**
     * 风机编码
     */
    @Size(max = 20, min = 1, message = "风机编码不能为空且不大于20字符")
    private String fanCode;

    /**
     * 删除标志
     */
    private Long delFlag;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setProId(Long proId) {
        this.proId = proId;
    }

    public Long getProId() {
        return proId;
    }

    public void setFanName(String fanName) {
        this.fanName = fanName;
    }

    public String getFanName() {
        return fanName;
    }

    public void setFanCode(String fanCode) {
        this.fanCode = fanCode;
    }

    public String getFanCode() {
        return fanCode;
    }

    public void setDelFlag(Long delFlag) {
        this.delFlag = delFlag;
    }

    public Long getDelFlag() {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("proId", getProId())
                .append("fanName", getFanName())
                .append("fanCode", getFanCode())
                .append("updateTime", getUpdateTime())
                .append("delFlag", getDelFlag())
                .toString();
    }

    /**
     * 项目名称
     */
    private String projectName;

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    private List<BoltDeviceInstance> deviceList = new ArrayList<>();

    public List<BoltDeviceInstance> getDeviceList() {
        return deviceList;
    }

    public void setDeviceList(List<BoltDeviceInstance> deviceList) {
        this.deviceList = deviceList;
    }

    private long boltCount;
    private long boltWarnCount;

    public long getBoltWarnCount() {
        return boltWarnCount;
    }

    public void setBoltWarnCount(long boltWarnCount) {
        this.boltWarnCount = boltWarnCount;
    }

    public long getBoltCount() {
        return boltCount;
    }

    public void setBoltCount(long boltCount) {
        this.boltCount = boltCount;
    }
}
