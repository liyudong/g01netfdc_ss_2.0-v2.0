package com.data.web.controller.fan_warning;

import com.data.common.utils.StringUtils;
import com.data.system.mapper.G01netfdcMapper;
import com.data.web.config.FanWarningConfig;
import com.data.common.utils.ExcelRead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Liu Haochen
 * @date 2021/12/6 11:46
 */
@Service
public class FanWarningService {
    private static final Logger log = LoggerFactory.getLogger(FanWarningService.class);
    @Autowired
    private FanWarningConfig config;

    @Autowired
    private G01netfdcMapper g01netfdcMapper;

    @Autowired
    Environment env;

    /**
     * 获取叶片、机组、塔筒、法兰盘监测数据
     *
     * @return
     */
    public Map<String, List<Map<String, Object>>> getFanWaningList(Map<String, String[]> idANDstate) {
        Map<String, List<Map<String, Object>>> tableMap = new LinkedHashMap<>();
        // try {
        //     // 连接数据库
        //     Connection conn = SQLServerUtil.getConn();
        //     //创建一个 Statement 对象来将 SQL 语句发送到数据库。
        //     Statement stat = conn.createStatement();

        // 一、判断是否空数据或无表
        String existsSql = config.getExistsSql(env);
        List<LinkedHashMap<String, Object>> rstables = g01netfdcMapper.getPublicItems(existsSql);
        // ResultSet rsTable = stat.executeQuery(existsSql);
        List<String> tableList = new ArrayList<>();
        if (rstables.size() < 1) {
            // SQLServerUtil.close(rsTable, stat, conn);
            // log.info(existsSql);
            log.warn(env.getProperty("fan_project_name") + "[叶片、机组、法兰盘、基础和塔筒]等所有数据表为空或不存在!");
            return tableMap;
        } else {
            config.getTableName(env).keySet().forEach((key) -> {
                rstables.forEach((map) -> {
                    String tableName = map.get("name").toString();
                    if (StringUtils.equals(tableName, key.toString())) {
                        tableList.add(tableName);
                    }
                });
                // System.out.println(tableList);
            });

        }
        // 二、准备监测客户端软件配置地址
        String excel_path = "config/风机说明参数配置.xls";
        Map<String, String> fanTextmap = new HashMap<>();
        List<List<Map<String, Object>>> excelSheetList = ExcelRead.ReadExcelByRC(excel_path, 0, -1, false, "0");
        if (excelSheetList != null) {
            excelSheetList.get(0).forEach((map) -> {
                String cell1 = map.get("1").toString();
                String key = StringUtils.substringBetween(cell1, "_", "_");
                key = StringUtils.isEmpty(key) ? StringUtils.substring(cell1, cell1.indexOf("_") + 1) : key;
                key = StringUtils.isEmpty(key) ? cell1 : key;
                fanTextmap.put(key, map.get("2").toString());
                // System.out.println("######" + fanTextmap + "######");
            });
        }
        log.info("对应风机编号有说明的风机数量为：【" + fanTextmap.size() + "】条。");
        // 三、根据不为空的表名按次序查询数据;
        // Map<String, Object> idANDstate = new TreeMap<>();//声明风机编号和状态Map
        for (String tableName : tableList) {
            StringBuilder sbSql = new StringBuilder(config.getFirstSql());
            sbSql.append(tableName);
            sbSql.append(config.getLastSql());
            // 获取结果集
            // ResultSet rsData = stat.executeQuery(sbSql.toString());
            List<LinkedHashMap<String, Object>> rsDataList = g01netfdcMapper.getPublicItems(sbSql.toString());
            List<Map<String, Object>> list = new ArrayList<>();
            // 1、把表类型传到前端y、j、f、jt、
            String type = config.getTableName(env).get(tableName);
            // 2、遍历取得的数据集
            for (int i = 0; i < rsDataList.size(); i++) {
                // Map<String, Object> rowData = new HashMap<>();//声明data数据Map
                // 3、获取该行的每各字段数据
                LinkedHashMap<String, Object> rowData = rsDataList.get(i);
                // 获取风机编号键值名
                String complete = rowData.get("complete").toString();


                String num = StringUtils.substringBetween(complete, "_", "_");
                num = StringUtils.isEmpty(num) ? StringUtils.substring(complete, complete.indexOf("_") + 1) : num;
                num = StringUtils.isEmpty(num) ? complete : num;
                rowData.put("num", num);
                // 4、取风机编号对应判断excel中是否存在该风机介绍，添加对应的文字说明，如果没有则默认常规分机
                if (fanTextmap.containsKey(num)) {
                    // String textKey = resultSet.getObject(1).toString();
                    rowData.put("fan_text", fanTextmap.get(num));
                } else {
                    rowData.put("fan_text", "常规风机");
                }
                //-----------------风机编号单独存放处理
                // 风机不存在，添加一条数据；
                String state = rowData.get("state").toString();
                String[] param;
                if (idANDstate.containsKey(num)) {
                    // 其它组件的状态非警告且当前组件的状态是警告
                    if (!idANDstate.get(num)[0].equals("警告") && state.equals("警告")) {
                        // System.out.println("之前" + idANDstate.get(num)[0]);
                        // 更新该风机的状态
                        idANDstate.get(num)[0] = state;
                        // System.out.println("之后" + idANDstate.get(num)[0]);
                    }
                } else {
                    // param = new String[]{state, complete};
                    param = new String[]{state};
                    idANDstate.put(num, param);
                }

                // System.out.println(fanIDandStatelist);
                // fanIDandStatelist.add(idANDstate);
                list.add(rowData);
                // System.out.println("完整数据如下：" + rowData.toString());
            }
            // System.out.println(type + tableName + "类型风机总数：" + list.size());
            tableMap.put(type, list);

        }
        // SQLServerUtil.close(rsTable, stat, conn);
        log.info("监测风机组件类型数：【" + tableMap.size() + "】条记录。");
        // 对风机ID进行排序
        // sortList(1, idANDstate);
        // System.out.println(idANDstate);

        // } catch (SQLException e) {
        //     log.error("SQL Server数据库连接失败", e);
        //     //e.printStackTrace();
        // }
        return tableMap;
    }

    /**
     * @description 对List集合按指定字段排序，flag值判断0为倒叙，1为正序
     * @author zhaoxinguo
     * @date 2022/2/26
     */
    public List<Map.Entry<String, Object>> sortMapKey(int flag, Map<String, Object> platformDataStatistics) {
        // 这里将map.entrySet()转换成list
        List<Map.Entry<String, Object>> list = new ArrayList<Map.Entry<String, Object>>(platformDataStatistics.entrySet());
        // 然后通过比较器来实现排序
        Collections.sort(list, new Comparator<Map.Entry<String, Object>>() {
            @Override
            public int compare(Map.Entry<String, Object> o1, Map.Entry<String, Object> o2) {
                BigDecimal divideResult1 = new BigDecimal(regInt(o1.getKey()));
                BigDecimal divideResult2 = new BigDecimal(regInt(o2.getKey()));
                if (flag == 0) {
                    return divideResult2.compareTo(divideResult1);
                } else {
                    return divideResult1.compareTo(divideResult2);
                }
            }
        });

        return list;
    }

    /***
     * 查询风机子表绘制图形性息
     * @param tableName- 子表名称
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return
     */
    public List<List<String>> getFanMonitorData(int flag, String tableName, String startDate, String endDate) {
        List<List<String>> dataList = new ArrayList<>();
        // 判断表是否存在
        String sql = config.getExistsOneTable(tableName);
        List<LinkedHashMap<String, Object>> tableData = g01netfdcMapper.getPublicItems(sql);
        if (tableData.size() < 1) {
            log.warn("该[dbo." + tableName + "]数据表不存在!");
            return dataList;
        }
        // 准备获取数据集sql
        sql = config.getFanMonitorDataSql(tableName, startDate, endDate);// 有时间范围
        if (flag == 0) {
            // 无时间范围，查询最近一个月
            sql = config.getLatelyTimeDataSql(tableName);
        }
        // 获取结果集
        List<LinkedHashMap<String, Object>> rsDataList = g01netfdcMapper.getPublicItems(sql);
        if (rsDataList.size() < 1) {
            log.info("[" + tableName + "]监测点下历史数据为空");
            return dataList;
        }
        // 装入list；
        List<String> columnNameList = new ArrayList<String>(rsDataList.get(0).keySet());
        // 1、index[0]第一组为通道名称
        dataList.add(columnNameList);
        columnNameList.forEach((key) -> {
            // 装填每列数据
            List<String> columnList = new ArrayList<>();
            // System.out.println(key);
            rsDataList.forEach((map) -> {
                String columnValue = StringUtils.isNull(map.get(key)) ? "0" : map.get(key).toString();
                columnList.add(columnValue);
            });
            // 2、index[1]第2组为x时间轴，剩下的每组为通道测点数据
            dataList.add(columnList);
        });
        // 返回所有列数据
        return dataList;
    }
    // public void sortList(int flag,String key, List<Map<String, Object>> platformDataStatistics) {
    //     platformDataStatistics.sort(new Comparator<Map<String, Object>>() {
    //         @Override
    //         public int compare(Map<String, Object> o1, Map<String, Object> o2) {
    //             BigDecimal divideResult1 = new BigDecimal(regInt(o1.get(key).toString()));
    //             BigDecimal divideResult2 = new BigDecimal(regInt(o2.get(key).toString()));
    //             if (flag == 0) {
    //                 return divideResult2.compareTo(divideResult1);
    //             } else {
    //                 return divideResult1.compareTo(divideResult2);
    //             }
    //         }
    //     });
    // }

    /***
     * 提取数字方法
     * @param str
     * @return
     */
    public String regInt(String str) {
        // String str = "love23next234csdn3423javaeye";
        String regEx = "[^0-9]";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        // System.out.println(m.replaceAll("").trim());
        return m.replaceAll("").trim();
    }

    /***
     * 返回项目名称
     *
     * @return
     */
    public String getProjectName() {

        String projectName = env.getProperty("fan_project_name");
        return StringUtils.isEmpty(projectName) ? "" : projectName;
    }
}
