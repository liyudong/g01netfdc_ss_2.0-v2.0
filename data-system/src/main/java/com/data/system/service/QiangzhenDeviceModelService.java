package com.data.system.service;

import com.data.system.domain.QiangzhenDeviceModel;
import com.data.system.domain.vo.QiangzhenDeviceModelVo;

import java.util.List;

/**
 * 强震_传感器设备模型表
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 10:57
 **/
public interface QiangzhenDeviceModelService {

    List<QiangzhenDeviceModel> queryList(QiangzhenDeviceModel qiangzhenDeviceModel);

    void add(QiangzhenDeviceModelVo deviceModelVo);

    void update(QiangzhenDeviceModel qiangzhenDeviceModel);

    void del(Integer id);

}
