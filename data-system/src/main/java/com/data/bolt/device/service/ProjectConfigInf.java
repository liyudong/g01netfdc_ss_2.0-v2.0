package com.data.bolt.device.service;



import com.data.common.bean.device.bolt.*;

import java.io.IOException;
import java.util.List;

/**
 * 项目配置文件操作接口
 * @author liyudong
 */
public interface ProjectConfigInf {
    /**
     * 读取所有采集仪配置
     * @return 配置列表
     */
    DataConfigBean getConfigBean() throws IOException;

    /**
     *
     * @param projectCode 项目编码
     * @return 采集仪列表
     */

    public List<BoltDeviceInstance> getProjectConfig(String projectCode) throws IOException;


    /**
     * 保存采集仪列表
     * @param  projectCode 项目编码
     * @param deviceList 采集仪列表
     *
     */
    void saveProjectDeviceConfig(String projectCode,List<BoltDeviceInstance> deviceList) throws Exception;

    /**
     * 删除项目配置
     * @param  projectCode 项目编码
     *
     *
     */
    void removeProjectDeviceConfig(String projectCode) throws Exception;

    /**
     * 写入文件
     * @param configBean
     * @return
     */

    void writeDataConfig(DataConfigBean configBean) throws   Exception;

    /**
     * 获取所有的产品列表
     * @return 产品列表
     */
    List<ProductTypeBean> getProductList() throws IOException;

    /**
     * 转化前端配置对象到配置文件对象
     * @param from
     * @return
     */
    DataConfig DataBeanTODataConfig(DataConfigBean from);

    /**
     * 转化配置文件对象到前端对象
     * @param from
     * @return
     */
    DataConfigBean DataConfigToDataBean(DataConfig from);
    List<FanBean> fanList();

    DataConfigBean getOldConfigBean() throws IOException;
}
