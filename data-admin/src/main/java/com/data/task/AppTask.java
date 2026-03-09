package com.data.task;

import com.data.AdminGlobal;
import com.data.common.bean.common.TreeNode;
import com.data.bolt.device.service.DeviceService;

import com.data.system.utils.PerformanceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author liyudong
 * @version 1.0
 * @description 系统定时任务
 * @date 2023/10/19 10:37:58
 */
@Component
@Slf4j
public class AppTask {

    @Autowired
    private DeviceService dbService;

    /**
     * 一分钟重新缓存数据
     */
    @Scheduled(cron = "0 0/1 *  * * ? ")
    public void fanTreeNodeTask() {

        try {
            log.info("加载风机树形数据");


            List<TreeNode> list = dbService.deviceTree();

            AdminGlobal.dataMap.put(AdminGlobal.fan_tree, list);

        } catch (Exception e) {
            log.info("发生异常{}", e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * 一分钟重新缓存数据
     */
    @Scheduled(cron = "0 0/1 *  * * ? ")
    public void performanceRecordTask() {

        try {
            PerformanceUtil.RecordCpuTime();
            PerformanceUtil.recordMemory();

        } catch (Exception e) {
            log.info("发生异常{}", e.getMessage());
            e.printStackTrace();
        }

    }


}
