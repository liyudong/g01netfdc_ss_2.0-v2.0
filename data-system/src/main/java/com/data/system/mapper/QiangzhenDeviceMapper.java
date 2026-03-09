package com.data.system.mapper;

import com.data.system.domain.QiangzhenDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 强震_传感器设备表 数据层
 * @author guoyuankun
 */

@Mapper
public interface QiangzhenDeviceMapper {

    List<QiangzhenDevice> queryList(@Param(value = "qiangzhenDevice") QiangzhenDevice qiangzhenDevice);

    int add(@Param(value = "qiangzhenDevice") QiangzhenDevice qiangzhenDevice);

    int update(@Param(value = "qiangzhenDevice") QiangzhenDevice qiangzhenDevice);

    int del(@Param(value = "id") Integer id);

}
