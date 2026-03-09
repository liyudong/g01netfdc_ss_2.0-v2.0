package com.data.system.service;

import com.data.common.core.domain.AjaxResult;
import com.data.system.domain.QiangzhenDevice;
import com.data.system.domain.vo.QiangzhenDeviceVo;

import java.util.List;

/**
 * 强震_传感器设备表
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 10:57
 **/
public interface QiangzhenDeviceService {


    List<QiangzhenDeviceVo> queryList(QiangzhenDevice qiangzhenDevice);

    AjaxResult add(QiangzhenDeviceVo qiangzhenDeviceVo);

    AjaxResult update(QiangzhenDeviceVo qiangzhenDeviceVo);

    void del(Integer id);

}
