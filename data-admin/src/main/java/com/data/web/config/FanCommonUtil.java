package com.data.web.config;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FanCommonUtil {
    private static final Logger log = LoggerFactory.getLogger(FanCommonUtil.class);

    /**
     * 获取C盘配置文件
     *
     * @param filePath
     * @return
     */
    public static List<String> getC_DiskConfig(String filePath) {
        List<String> res = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            log.warn("该配置文件不存在:" + filePath);
            return res;
        }
        List<String> txtLineList = FileUtil.readLines(file, "GBK");
        // 获取第一行的表名前缀
        String tbFristName = txtLineList.get(0);
        for (int i = 1; i < txtLineList.size(); i++) {
            String txtLine = txtLineList.get(i);
            if (StrUtil.isEmptyIfStr(txtLine)) continue;
            if (StrUtil.contains(txtLine, "|")) {
                // 处理每行字符串截取“|”之前的表名
                String tbName = tbFristName + "_" +
                        StrUtil.subBefore(txtLine, "|", false)
                                .replaceAll("/", "_")
                                .replaceAll("\\s*", "");
                res.add(tbName);
                // System.out.println(tbName);
            }
        }

        return res;
    }

    /**
     * 获取Json5文件配置
     *
     * @param filePath
     * @return
     */
    public static JsonObject boltConfig(String filePath) {
        // vertx_connector2.0_setup/config/json_config/config.json5
        JsonObject config;
        if (!FileUtil.exist(filePath)) {
            log.warn("该配置文件不存在:" + filePath);
            return new JsonObject();
        }
        config = new JsonObject(FileUtil.readString(FileUtil.file(filePath), CharsetUtil.charset("UTF-8")));
        // System.out.println(config);
        return config;
    }

    public static void main(String[] args) {
        // vertx_connector2.0_setup/config/json_config/config.json5
        // getC_DiskConfig("C:/Users/root/Downloads/数据接收软件参数配置文件-苍南4号.txt");
        // getC_DiskConfig("C:/Users/root/Downloads/数据接收软件参数配置文件-清晖园.txt");
        String filePath = System.getProperty ("user.dir")+"/vertx_connector2.0_setup/config/json_config/config.json5";
        JsonObject config = boltConfig(filePath);
        System.out.println(System.getProperty ("user.dir"));
        System.out.println(config);
    }
}

