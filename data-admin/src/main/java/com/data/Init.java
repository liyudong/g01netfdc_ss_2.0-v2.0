package com.data;

import com.data.task.AppTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @author liyudong
 * @version 1.0
 * @description 初始化系统预定义操作
 * @date 2023/10/19 10:36:59
 */
@Component
public class Init {
    @Autowired
    private AppTask appTask;
    @PostConstruct
    public  void start(){


    }


}
