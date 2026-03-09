package com.data.system.service.impl;

import com.data.common.core.domain.AjaxResult;
import com.data.common.utils.StringUtils;
import com.data.common.utils.bean.BeanUtils;
import com.data.system.domain.QiangzhenDevice;
import com.data.system.domain.vo.QiangzhenDeviceVo;
import com.data.system.mapper.QiangzhenDeviceMapper;
import com.data.system.mapper.QiangzhenDeviceModelMapper;
import com.data.system.service.QiangzhenDeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 强震_传感器设备 实现类
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 11:09
 **/
@Service
public class QiangzhenDeviceServiceImpl implements QiangzhenDeviceService {

    private static final Logger log = LoggerFactory.getLogger(QiangzhenDeviceServiceImpl.class);

    @Resource
    QiangzhenDeviceMapper qiangzhenDeviceMapper;

    @Override
    public List<QiangzhenDeviceVo> queryList(QiangzhenDevice qiangzhenDevice) {
        List<QiangzhenDeviceVo> rsList = new ArrayList<>();

        List<QiangzhenDevice> deviceList = qiangzhenDeviceMapper.queryList(qiangzhenDevice);
        if(null != deviceList && !deviceList.isEmpty()){
            for (QiangzhenDevice device : deviceList) {
                QiangzhenDeviceVo deviceVo = new QiangzhenDeviceVo();
                BeanUtils.copyProperties(device, deviceVo);
                QiangzhenDeviceVo.CGposit cGposit = new QiangzhenDeviceVo.CGposit();
                cGposit.setX(device.getPosit_x());
                cGposit.setY(device.getPosit_y());
                cGposit.setZ(device.getPosit_z());
                deviceVo.setcGposit(cGposit);
                rsList.add(deviceVo);
            }
        }
        log.info("设备 - 查询列表， 数量：{}", rsList.size());
        return rsList;
    }

    @Override
    public AjaxResult add(QiangzhenDeviceVo deviceVo) {
        if(null == deviceVo || null == deviceVo.getcGposit()){
            return AjaxResult.error("设备信息、坐标不能为空");
        }
        QiangzhenDevice param = new QiangzhenDevice();
        param.setTopic(deviceVo.getTopic());
        List<QiangzhenDevice> dList = qiangzhenDeviceMapper.queryList(param);
        if(null != dList && dList.size() > 0){
            return AjaxResult.error("Topic不能重复！");
        }
        int num = qiangzhenDeviceMapper.add(convert(deviceVo));
        if(num > 0){
            return AjaxResult.success();
        }else {
            return AjaxResult.error("添加失败");
        }
    }

    @Override
    public AjaxResult update(QiangzhenDeviceVo deviceVo) {
        if(deviceVo == null || deviceVo.getId() == null || deviceVo.getId() < 1){
            return AjaxResult.error("设备ID不能为空");
        }
        QiangzhenDevice param = new QiangzhenDevice();
        param.setTopic(deviceVo.getTopic());
        List<QiangzhenDevice> dList = qiangzhenDeviceMapper.queryList(param);
        if(null != dList && dList.size() > 0){
            if(dList.get(0).getId().intValue() != deviceVo.getId().intValue()){
                return AjaxResult.error("Topic不能重复！");
            }
        }
        int num = qiangzhenDeviceMapper.update(convert(deviceVo));
        if(num > 0){
            return AjaxResult.success();
        }else {
            return AjaxResult.error("更新失败");
        }
    }

    @Override
    public void del(Integer id) {
        if(null != id && id <= 0){
            log.error("设备 - 删除， 设备id不能为空");
            return;
        }
        qiangzhenDeviceMapper.del(id);
    }

    /**
     * 接收参数VO转换实体
     * @param deviceVo
     * @return
     */
    private QiangzhenDevice convert(QiangzhenDeviceVo deviceVo){
        QiangzhenDevice device = new QiangzhenDevice();
        if(deviceVo == null){
            return device;
        }

        BeanUtils.copyProperties(deviceVo, device);
        if(deviceVo.getcGposit() != null){
            device.setPosit_x(deviceVo.getcGposit().getX());
            device.setPosit_y(deviceVo.getcGposit().getY());
            device.setPosit_z(deviceVo.getcGposit().getZ());
        }

        return device;
    }



}
