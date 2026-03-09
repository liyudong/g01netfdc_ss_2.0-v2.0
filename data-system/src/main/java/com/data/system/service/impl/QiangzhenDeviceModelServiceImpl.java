package com.data.system.service.impl;

import com.data.common.utils.StringUtils;
import com.data.common.utils.bean.BeanUtils;
import com.data.system.domain.QiangzhenDeviceModel;
import com.data.system.domain.vo.QiangzhenDeviceModelVo;
import com.data.system.mapper.QiangzhenDeviceModelMapper;
import com.data.system.service.QiangzhenDeviceModelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 强震_传感器设备模型 实现类
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 11:09
 **/
@Service
public class QiangzhenDeviceModelServiceImpl implements QiangzhenDeviceModelService {

    private static final Logger log = LoggerFactory.getLogger(QiangzhenDeviceModelServiceImpl.class);

    @Resource
    QiangzhenDeviceModelMapper qiangzhenDeviceModelMapper;

    @Override
    public List<QiangzhenDeviceModel> queryList(QiangzhenDeviceModel qiangzhenDeviceModel) {
        return qiangzhenDeviceModelMapper.queryList(qiangzhenDeviceModel);
    }

    @Override
    public void add(QiangzhenDeviceModelVo deviceModelVo) {
        QiangzhenDeviceModel qiangzhenDeviceModel = new QiangzhenDeviceModel();
        BeanUtils.copyProperties(deviceModelVo, qiangzhenDeviceModel);
        qiangzhenDeviceModelMapper.add(qiangzhenDeviceModel);
    }

    @Override
    public void update(QiangzhenDeviceModel qiangzhenDeviceModel) {
        if(qiangzhenDeviceModel == null || qiangzhenDeviceModel.getId() == null || qiangzhenDeviceModel.getId() <= 0){
            log.error("设备模型 - 更新失败, ID不合法！");
            return;
        }
        if(StringUtils.isEmpty(qiangzhenDeviceModel.getName())){
            log.error("设备模型 - 更新失败, 模型名称不能为空！");
            return;
        }
        qiangzhenDeviceModelMapper.update(qiangzhenDeviceModel);
    }

    @Override
    public void del(Integer id) {
        if(id == null || id <= 0){
            log.error("设备模型 - 删除失败, ID不合法！");
            return;
        }
        qiangzhenDeviceModelMapper.del(id);
    }
}
