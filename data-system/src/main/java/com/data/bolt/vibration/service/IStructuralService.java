package com.data.bolt.vibration.service;


import com.data.bolt.vibration.bean.StructuralConfigBean;
import com.data.common.bean.common.OperationResult;

/**
 * @author liyudong
 * @version 1.0
 * @description 结构震动接口
 * @date 2023/10/27 13:57:19
 */
public interface IStructuralService {
    /**
     * 从外部磁盘读取结构震动文件
     * @return
     */
    public StructuralConfigBean readFromFile();



    /**
     * 同步外部项目到系统中
     * @param project
     */
   public OperationResult<String> synchronizeProject(StructuralConfigBean project);
}
