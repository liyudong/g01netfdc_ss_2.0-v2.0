package com.data.system.service.impl;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.data.common.constant.Constants;
import com.data.common.handler.db.sql.BoltSqlHandler;
import com.data.common.utils.DateUtils;
import com.data.common.utils.StringUtils;
import com.data.system.mapper.BoltConfigMapper;
import com.data.system.mapper.BoltLooseMapper;
import com.data.system.service.BoltConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 螺栓松动角度重置配置表 实现
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/10/14 13:16
 **/
@Service
public class BoltConfigServiceImpl implements BoltConfigService {

    @Resource
    BoltConfigMapper boltConfigMapper;

    @Resource
    BoltLooseMapper boltLooseMapper;

    @Autowired
    private Environment env;

    @Override
    public void reset(String name) {
        // if(StringUtils.isEmpty(name)){
        //     name = Constants.DEF_BOLT_NAME;
        // }
        String firstTableName = env.getProperty("fan_project_name") + "_" + name;

        // 螺栓表是否存在
        String existSql = BoltSqlHandler.existTableSql(firstTableName);
        List<String> columsList = boltLooseMapper.executeQueryListStr(existSql);
        StringBuilder columsASstr = new StringBuilder();
        if (columsList == null || columsList.size() == 0) {
            return;
        } else {
            for (int i = 1; i < columsList.size(); i++) {
                String colums = columsList.get(i);
                if (StrUtil.contains(colums, "正向最大值")) {
                    columsASstr.append(",");
                    columsASstr.append(colums);
                    columsASstr.append(" AS 'peak_");
                    columsASstr.append(colums.replace("通道", "").replace("正向最大值", "'"));
                }
            }
            // columsASstr.append(" FROM ").append(firstTableName);
        }
        // System.out.println(columsASstr);
        // 查询最新数据（1条）


        // 获取最后一条数据，当作抵消峰值，入库 bolt_config
        String sql = BoltSqlHandler.queryLastOne(columsASstr.toString(), firstTableName);
        List<LinkedHashMap<String, Object>> boltList = boltLooseMapper.executeQuery(sql);
        if (boltList != null && boltList.size() > 0) {
            LinkedHashMap<String, Object> boltConfigMap = new LinkedHashMap<>();

            boltConfigMap.put("wind_name", name);
            boltConfigMap.put("create_time", DateUtils.getTime());
            boltConfigMap.put("chl_data", ArrayUtil.toString(
                            ArrayUtil.remove(boltList.get(0).values().toArray(), 0))
                    .replace("[", "")
                    .replace("]", ""));
            // boltConfigMap.put("peak_1", boltConfigMap.get("peak_1"));
            // boltConfigMap.put("peak_2", boltConfigMap.get("peak_2"));
            // boltConfigMap.put("peak_3", boltConfigMap.get("peak_3"));
            // boltConfigMap.put("peak_4", boltConfigMap.get("peak_4"));
            // boltConfigMap.put("peak_5", boltConfigMap.get("peak_5"));
            // boltConfigMap.put("peak_6", boltConfigMap.get("peak_6"));
            // boltConfigMap.put("peak_7", boltConfigMap.get("peak_7"));
            // boltConfigMap.put("peak_8", boltConfigMap.get("peak_8"));
            // boltConfigMap.put("peak_9", boltConfigMap.getOrDefault("peak_9", 0L));
            // boltConfigMap.put("peak_10", boltConfigMap.getOrDefault("peak_10", 0L));
            // boltConfigMap.put("peak_11", boltConfigMap.getOrDefault("peak_11", 0L));
            // boltConfigMap.put("peak_12", boltConfigMap.getOrDefault("peak_12", 0L));
            // boltConfigMap.put("peak_13", boltConfigMap.getOrDefault("peak_13", 0L));
            // boltConfigMap.put("peak_14", boltConfigMap.getOrDefault("peak_14", 0L));
            // boltConfigMap.put("peak_15", boltConfigMap.getOrDefault("peak_15", 0L));
            // boltConfigMap.put("peak_16", boltConfigMap.getOrDefault("peak_16", 0L));

            if (queryBoltConfigMap(name) == null) {
                boltConfigMapper.save(boltConfigMap);
            } else {
                boltConfigMapper.update(boltConfigMap);
            }
        }
    }

    @Override
    public Map<String, Object> queryBoltConfigMap(String name) {
        if (StringUtils.isEmpty(name)) {
            name = Constants.DEF_BOLT_NAME;
        }
        List<LinkedHashMap<String, Object>> rsList = boltConfigMapper.queryOneByWindName(name);
        if (rsList == null || rsList.size() == 0) {
            return null;
        }
        return rsList.get(0);
    }


}
