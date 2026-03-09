package com.data.system.mapper;

import com.data.system.domain.QiangzhenDeviceModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 强震_传感器设备模型表 数据层
 * @author guoyuankun
 */
@Mapper
public interface QiangzhenDeviceModelMapper {

    List<QiangzhenDeviceModel> queryList(@Param(value = "qiangzhenDeviceModel") QiangzhenDeviceModel qiangzhenDeviceModel);

    int add(@Param(value = "qiangzhenDeviceModel") QiangzhenDeviceModel qiangzhenDeviceModel);

    int update(@Param(value = "qiangzhenDeviceModel") QiangzhenDeviceModel qiangzhenDeviceModel);

    int del(@Param(value = "id") Integer id);

}
