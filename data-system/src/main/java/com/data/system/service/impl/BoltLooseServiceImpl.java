package com.data.system.service.impl;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.data.bolt.device.service.DeviceService;
import com.data.common.constant.Constants;
import com.data.common.enums.WarnColorEnums;
import com.data.common.handler.db.DbService;
import com.data.common.handler.db.sql.BoltSqlHandler;
import com.data.common.utils.StringUtils;
import com.data.system.mapper.BoltLooseMapper;
import com.data.system.service.BoltConfigService;
import com.data.system.service.BoltLooseService;
import io.vertx.core.json.JsonObject;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 螺栓松动服务实现
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/23 12:02
 **/
@Service
public class BoltLooseServiceImpl implements BoltLooseService {
    private static final Logger log = LoggerFactory.getLogger(BoltLooseServiceImpl.class);
    @Resource
    BoltLooseMapper boltLooseMapper;

    @Resource
    BoltConfigService boltConfigService;

    @Autowired
    private Environment env;
    @Autowired
    private SqlSessionFactory sqlSessionFactory;
    @Autowired
    private DeviceService deviceService;

    @Override
    public List<Map<String, Object>> getBoltList(String name, JsonObject device) {
        String firstTableName = env.getProperty("fan_project_name") + "_" + name;
        if (StringUtils.isEmpty(name)) {
            firstTableName = env.getProperty("fan_project_name") + "_" + Constants.DEF_BOLT_NAME;
        }
        // 螺栓表是否存在
        String existSql = BoltSqlHandler.existTableSql(firstTableName);
        List<String> columsList = boltLooseMapper.executeQueryListStr(existSql);
        StringBuilder columsASstr = new StringBuilder();
        if (columsList == null || columsList.size() == 0) {
            return emptyList(device.getJsonArray("chl_address_list").size());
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
        String sql = BoltSqlHandler.queryLastOne(columsASstr.toString(), firstTableName);
        List<LinkedHashMap<String, Object>> boltList = boltLooseMapper.executeQuery(sql);
        if (boltList == null || boltList.size() == 0) {
            return emptyList(device.getJsonArray("chl_address_list").size());
        }

        // 查询通道状态（是否掉线：24小时之内没有变化）
        String columsASstrSql = columsASstr.toString()
                .replaceAll("通道", "SUM(通道")
                .replaceAll("正向最大值", "正向最大值)");
        String stateSql = BoltSqlHandler.queryStateByTime(columsASstrSql, firstTableName);
        List<LinkedHashMap<String, Object>> stateList = boltLooseMapper.executeQuery(stateSql);

        // 获取风机螺栓松动角度配置
        Map<String, Object> boltConfigMap = boltConfigService.queryBoltConfigMap(name);

        if (boltConfigMap != null && boltConfigMap.get("chl_data") != null) {
            List<String> stateArr = StrUtil.split(boltConfigMap.get("chl_data").toString(), ",");
            int stateCount = stateArr.size() < 1 ? boltList.get(0).size() - 1 : stateArr.size();
            for (int i = 0; i < stateCount; i++) {
                double value = 0;
                if (stateArr != null && stateArr.get(i) != null && Double.valueOf(stateArr.get(i)) > 0)
                    value = Double.valueOf(stateArr.get(i));
                boltConfigMap.put("peak_" + (i + 1), value);
            }
            boltConfigMap.remove("chl_data");
        }
        return new ArrayList<>(packet(boltList.get(0), stateList, boltConfigMap));
    }

    // 表不存在时，返回默认掉线状态
    private List<Map<String, Object>> emptyList(int len) {
        List<Map<String, Object>> resultList = new LinkedList<>();

        for (int i = 1; i <= len; i++) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("id", i);
            resultMap.put("Bcolor", WarnColorEnums.GREY.getBolt());
            resultMap.put("Rcolor", WarnColorEnums.GREY.getRgba());
            resultMap.put("Rnum", 0.0);

            resultList.add(resultMap);
        }

        return resultList;
    }

    private List<Map<String, Object>> packet(Map<String, Object> map, List<LinkedHashMap<String, Object>> stateList, Map<String, Object> boltConfigMap) {
        List<Map<String, Object>> resultList = new LinkedList<>();
        // 一个风机，采集仪和传感器都断电时，要把全部螺栓掉线置灰 powerDown
        int powerDown = 0;
        Map<String, Object> stateMap = new HashMap<>();
        if (stateList != null && stateList.size() > 0 && stateList.get(0) != null) {
            stateMap = stateList.get(0);
        } else {
            powerDown = 1;
        }

        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String k = entry.getKey();
            Object v = entry.getValue();
            if (v instanceof Number) {
                BigDecimal f1 = boltConfigMap == null ? BigDecimal.ZERO : BigDecimal.valueOf((double) boltConfigMap.get(k));     // 抵消峰值
                BigDecimal f = new BigDecimal(v.toString());
                BigDecimal rnum = calcRnum(f, f1);   // 螺栓松动峰值(重置后真实角度值)
                WarnColorEnums colorEnum = WarnColorEnums.getEnum(rnum.doubleValue());

                String id = k.split("_")[1];

                // 角度为0时，判断设备是否掉线
                // 24小时各通道的值都是为0，无数据基本上就认为是掉线了，不用再判断角度，判断角度进不去if
                // if (rnum.compareTo(BigDecimal.ZERO) == 0) {
                if (stateMap.containsKey(k) && ((double) stateMap.get(k)) == 0) {
                    // 设备已掉线
                    colorEnum = WarnColorEnums.GREY;
                    rnum = new BigDecimal(0);
                }
                //}


                // 一个风机，采集仪和传感器都断电时，要把全部螺栓掉线置灰 powerDown
                if (powerDown == 1) {
                    colorEnum = WarnColorEnums.GREY;
                    rnum = new BigDecimal(0);
                }

                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("id", id);
                resultMap.put("Bcolor", colorEnum.getBolt());
                resultMap.put("Rcolor", colorEnum.getRgba());
                resultMap.put("Rnum", rnum);

                resultList.add(resultMap);
            }
        }
        return resultList;
    }

    @Override
    public Map<String, List<Object>> getBoltListByTime(String name, String channel, String startTime, String endTime) throws SQLException {


        boolean exitFlag = deviceService.exitsTable(name);
        String column = "通道" + channel + "正向最大值" + "," + "时间";
        String existSql = "select " + column + " from " + name+" where 1=1 ";
        if(!StringUtils.isEmpty(startTime)){
            startTime = startTime.replaceAll("\\s"," ");
            existSql = existSql+" and 时间>='"+startTime+"'";
        }
        if(!StringUtils.isEmpty(endTime)){
            endTime = endTime.replaceAll("\\s"," ");
            existSql = existSql+" and 时间<='"+endTime+"'";
        }
        existSql = existSql+" order by 时间 ";
        log.info("existSql={}", existSql);
        List<Object> valueList = new ArrayList<>();
        List<Object> timeList = new ArrayList<>();
        if(exitFlag){
            try (SqlSession session = sqlSessionFactory.openSession(); Connection con = session.getConnection()) {
                try (Statement state = con.createStatement(); ResultSet rs = state.executeQuery(existSql);) {
                    while (rs.next()) {
                        valueList.add(rs.getObject("通道" + channel + "正向最大值"));
                        timeList.add(rs.getString("时间"));
                    }
                }
            }
        }

        Map<String, List<Object>> boltTrendMap = new HashMap<>();


        boltTrendMap.put("time", timeList);
        boltTrendMap.put("peak", valueList);

        return boltTrendMap;
    }

    /**
     * 计算螺栓松动角度值
     *
     * @param f  螺栓松动传感器角度值
     * @param f1 上次重置时保存的抵消角度值
     * @return java.lang.Number     真实角度值
     * @author guoyuankun
     * @date 2022/10/14 14:30
     **/
    private BigDecimal calcRnum(BigDecimal f, BigDecimal f1) {
        // BigDecimal angle = new BigDecimal(360);
        // // rnum = 360 + f - f1    rnum >= 360 ? (rnum - 360) : rnum
        // BigDecimal rnum = angle.add(f).subtract(f1);
        // BigDecimal calcRnum = rnum.compareTo(angle) >= 0 ? rnum.subtract(angle) : rnum;
        // if (calcRnum.compareTo(BigDecimal.valueOf(358)) >= 0 || calcRnum.compareTo(BigDecimal.valueOf(1)) <= 0) {
        //     calcRnum = BigDecimal.valueOf(0);
        // }
        // return calcRnum.setScale(2, BigDecimal.ROUND_UP);  // 保留2位
        double calcRnum = Math.abs(f.subtract(f1).doubleValue());
        if (calcRnum >= 358 || calcRnum <= 1) {
            calcRnum = 0;
        }
        return BigDecimal.valueOf(calcRnum).setScale(2, BigDecimal.ROUND_UP);  // 保留2位
    }

    /***
     * 获取历史峰值曲线聚合后的数据统计图数据
     * @return
     */
    public List<LinkedHashMap<String, Object>> getHostoryCurveByFan(Map param) {
        List<LinkedHashMap<String, Object>> rsDataList = new ArrayList<>();
        List<LinkedHashMap<String, Object>> finalDataList = new ArrayList<>();
        // 获取结果集
        if (StringUtils.isNull(param.get("table_name"))) {
            log.warn("该历史峰值曲线的测点为空，请检查！");
            return rsDataList;
        }

        String firstTableName = StringUtils.trim(param.get("table_name").toString());
        // 1、查询列名称 并判断表是否存在
        String existSql = BoltSqlHandler.existTableSql(firstTableName);
        List<String> columsList = boltLooseMapper.executeQueryListStr(existSql);

        if (columsList == null || columsList.size() == 0) {
            return rsDataList;
        }
        // 参考sql
        StringBuffer dataSql = new StringBuffer("select max([时间]) as 时间 ");

        columsList.forEach(column -> {
            if (StrUtil.contains(column, "均值")) {
                //保留两位
                dataSql.append(",Convert(decimal(10,2),ISNULL(avg([");
                dataSql.append(column);
                dataSql.append("]),NULL)) as " + column);
            }
        });
        dataSql.append(" from dbo." + firstTableName +" where 1=1 ");
        // 判断时间条件
        String whereTime = "";
        if (!StrUtil.isEmptyIfStr(param.get("startTime"))) {
            dataSql.append(" and  [时间]>='" + param.get("startTime").toString()+"'")  ;

        }
        if ( !StrUtil.isEmptyIfStr(param.get("endTime"))) {
            dataSql.append( " and  [时间]<='" + param.get("endTime").toString()+ "' ");

        }
        //dataSql.append(" and ")
        dataSql.append(whereTime);
        dataSql.append(" GROUP BY DATEPART(YEAR,[时间]),DATEPART(MONTH,[时间]),DATEPART(DAY,[时间]) ");
        // 判断聚合条件，默认以天为单位
        if (!StrUtil.isEmptyIfStr(param.get("groupOption"))) {
            String groupOption = param.get("groupOption").toString();
            if (StrUtil.equals(groupOption.trim(), "h"))
                dataSql.append(",DATEPART(HOUR,[时间])");
            if (StrUtil.equals(groupOption.trim(), "m"))
                dataSql.append(",DATEPART(HOUR,[时间]),DATEPART(MINUTE,[时间])");
        }
        dataSql.append(" ORDER BY 时间 DESC");

     log.info("sql={}",dataSql.toString());
        rsDataList = boltLooseMapper.executeQuery(dataSql.toString());

        rsDataList.forEach(k->{
            LinkedHashMap<String, Object> innerMap = new LinkedHashMap<>();
            innerMap.put("时间",k.get("时间"));
            columsList.stream().filter((a)-> a.contains("均值")).collect(Collectors.toList()).forEach(b->{
                innerMap.put(b,k.getOrDefault(b,""));

            });
            finalDataList.add(innerMap);
        });
        //排序，按照时间升序
        finalDataList.sort((a, b) -> {
            if (a.get("时间") != null && b.get("时间") != null) {
                return a.get("时间").toString().compareTo(b.get("时间").toString());
            }
            return 0;
        });
        if (finalDataList.size() < 1) {
            log.info("测点[" + firstTableName + "]下历史数据为空");
        }
        // 返回所有列数据
        return finalDataList;
    }

    /***
     * 获取历史峰值曲线聚合后的数据统计图数据
     * @return
     */
    public List<LinkedHashMap<String, Object>> getHostoryCurveListAll(Map param) {
        List<LinkedHashMap<String, Object>> rsDataList = new ArrayList<>();
        // 获取结果集
        if (StringUtils.isNull(param.get("table_name"))) {
            log.warn("该历史峰值曲线的测点为空，请检查！");
            return rsDataList;
        }

        String firstTableName = StringUtils.trim(param.get("table_name").toString());
        // 1、查询列名称 并判断表是否存在
        String existSql = BoltSqlHandler.existTableSql(firstTableName);
        List<String> columsList = boltLooseMapper.executeQueryListStr(existSql);
        // StringBuilder columsASstr = new StringBuilder();
        if (columsList == null || columsList.size() == 0) {
            return rsDataList;
        }
        // 参考sql
        StringBuffer dataSql = new StringBuffer("select ");

        // 2、 获取结果集
        // 数据长度
        // String history_data_long = env.getProperty("data.history_data_long");
        // dataSql.append(history_data_long);
        if (columsList.size() < 1) {
            dataSql.append(" * ");
        }


        // columsList.forEach(column -> {
        //     // String column_name = map;
        //     dataSql.append(",[");
        //     dataSql.append(column);
        //     dataSql.append("]");
        // });
        dataSql.append(ArrayUtil.join(columsList.toArray(), ","));
        dataSql.append(" from dbo." + firstTableName + " order by [时间] desc");
        // System.out.println("=============" + dataSql.toString());
        rsDataList = boltLooseMapper.executeQuery(dataSql.toString());
        // System.out.println(dbDataList.get(0));
        if (rsDataList.size() < 1) {
            log.info("测点[" + firstTableName + "]下历史数据为空");
        }
        // 返回所有列数据
        return rsDataList;
    }
}
