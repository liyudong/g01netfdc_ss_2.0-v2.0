package com.data.web.controller.longyangxia;

import com.data.web.controller.common.SQLServerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Liu Haochen
 * @date 2021/11/2 11:46
 */
@Service
public class LyxMonitorService {
    @Autowired
    private LyxFileStaticConfig lyxFileStaticConfig;

    /**
     * 处理轮播图路径
     *
     * @return
     */
    public List<String> rotation() {
        List<String> resultList = new ArrayList<>();
        File file = new File(lyxFileStaticConfig.resource_path+lyxFileStaticConfig.img_local_path);
        // 如果这个路径是文件夹
        if (file.isDirectory()) {
            // 获取路径下的所有文件
            File[] files = file.listFiles();
            for (int i = 0; i < files.length; i++) {
                // 如果还是文件夹 递归获取里面的文件 文件夹
                // System.out.println("目录：" + files[i].getName());
                resultList.add(lyxFileStaticConfig.images_path + files[i].getName());
            }

        }
        return resultList;
    }

    /**
     * sql server中的强震数据表
     *
     * @return
     */
    public List<Map<String, String>> getQiangzhentable() {
        List<Map<String, String>> resultList = SQLServerUtil.getGangzhenList();
        return resultList;
    }

    public List<Map<String, String>> getQiangzhenListBanner() {
        List<Map<String, String>> resultList = SQLServerUtil.getGangzhenListBanner();
        return resultList;
    }

    public static void main(String[] args) {
        LyxMonitorService lyx = new LyxMonitorService();
        lyx.rotation();
    }
}
