package com.data.system.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.data.common.utils.ExcelRead;
import com.data.common.utils.StringUtils;
import com.data.system.mapper.GsnLocalVibrationEventMapper;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.LineIterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.File;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Liu Haochen
 * @date 2021/12/6 11:46
 */
@Service
public class GsnLocalVibrationEventService {
    private static final Logger log = LoggerFactory.getLogger(GsnLocalVibrationEventService.class);

    List<LinkedHashMap<String, Object>> localGsnDataList;
    private String formater = "yyyy/MM/dd HH:mm:ss.SSS";
    @Autowired
    private GsnLocalVibrationEventMapper glveMapper;

    @Autowired
    private Environment env;

    public Environment getEnv() {
        return env;
    }

    /***
     * 查询本地自建台网设备信息
     * @return
     */
    public List<LinkedHashMap<String, Object>> getSysCustomLocalGSNData(Map map) {
        // INSERT INTO [dbo].[gsn_local_vibration_event] ([device_id], [create_time], [device_longitude], [device_latitude], [device_location], [device_status])
        // VALUES (4,'2022-04-28 14:17:35','103.666133','37.928907','阿拉善盟阿拉善左旗',0);

        // 获取结果集
        // String sql = "select * from dbo.gsn_local_vibration_event t order by t.device_id";
        // List<LinkedHashMap<String, Object>> rsDataList = glveMapper.getPublicItems(sql);
        // if (rsDataList.size() < 1) {
        //     log.info("[gsn_local_vibration_event]监测点下历史数据为空");
        // }
        init();
        // 返回所有列数据
        return localGsnDataList;
    }

    /***
     * 查询全部强震烈度
     * @param map
     * @return
     */
    public Map<String, List<LinkedHashMap<String, String>>> getQiangzhentable(Map map) {
        // String name = null;
        // String startTime = null;
        // String endTime = null;
        // if (map.get("name") != null) {
        //     name = map.get("name").toString();
        // }
        // if (map.get("startTime") != null) {
        //     startTime = map.get("startTime").toString();
        // }
        // if (map.get("endTime") != null) {
        //     endTime = map.get("endTime").toString();
        // }

        Map<String, List<LinkedHashMap<String, String>>> groupByTime = new LinkedHashMap();
        glveMapper.getQiangzhentable(map).stream().forEach(item -> {
            String key = item.get("time");
            if (groupByTime.containsKey(key)) {
                groupByTime.get(key).add(item);
                return;
            }
            List<LinkedHashMap<String, String>> newItem = new ArrayList<>();
            newItem.add(item);
            groupByTime.put(key, newItem);
        });

        return groupByTime;
    }

    /***
     * 查询单条强震烈度
     * @param map
     * @return
     */
    public List<LinkedHashMap<String, String>> getQiangzhentableByOne(Map map) {
        // String name = null;
        // if (map.get("name") != null) {
        //     name = map.get("name").toString();
        // }

        return glveMapper.getQiangzhentable(map);
    }

    /***
     * 查询微震事件信息
     * @return
     */
    public List<LinkedHashMap<String, Object>> getMicroseismicListData(Map param) {

        List<LinkedHashMap<String, Object>> rsDataList = new ArrayList<>();
        String fileName = env.getProperty("microseismic_file_path");
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                log.warn("微震震源文件不存在:" + fileName);
                return rsDataList;
            }
            // 获取结果集
            List<String> txtLineList = FileUtils.readLines(file, "GBK");
            txtLineList.forEach((value) -> {
                // System.out.println(value);
                String[] lineList = StringUtils.split(value, ";");
                // System.out.println("\r\n微震信息表：" + lineList);
                LinkedHashMap<String, Object> map = new LinkedHashMap<>();
                map.put("longitude", lineList[0].trim());
                map.put("latitude", lineList[1].trim());
                map.put("altitude", lineList[2].trim());
                map.put("depth", lineList[3].trim());
                map.put("happen_time", lineList[4].trim());
                map.put("level", lineList[5].trim());
                map.put("filepath", lineList[6].trim().replace("\\", "/"));
                rsDataList.add(map);
            });
            log.info("微震震源信息txt文件表：" + txtLineList.size() + "条!");

        } catch (Exception e) {
            log.error("微震震源信息表读取失败！", e);
        }

        // 返回所有列数据
        return rsDataList;
    }

    /***
     *查询地震局的台网时间信息
     * @param param
     * @return
     */
    public List<String> getMicroShockByGsnVibrationTime(Map param) {
        String sql = "SELECT event_time FROM [dbo].[gsn_vibration_event]";
        List<String> rsDataList = glveMapper.getPublicListByStr(sql);
        // System.out.println("=========== =\r\n" + rsDataList);
        return rsDataList;
    }

    /***
     * 获取历史峰值曲线统计图数据
     * @return
     */
    public List<LinkedHashMap<String, Object>> getHostoryCurveListService(Map param) {
        List<LinkedHashMap<String, Object>> rsDataList = new ArrayList<>();
        // 获取结果集
        if (StringUtils.isNull(param.get("table_name"))) {
            log.warn("该历史峰值曲线的测点为空，请检查！");
            return rsDataList;
        }

        String tableName = StringUtils.trim(param.get("table_name").toString());
        // 判断表是否存在
        String sql = "select top 1 name from sysObjects where Id=OBJECT_ID(N'dbo." + tableName + "') and xtype='U'";
        String tableData = glveMapper.getPublicStringByStr(sql);
        if (StringUtils.isEmpty(tableData)) {
            log.warn("该[dbo." + tableName + "]数据表不存在!");
            return rsDataList;
        }

        // 1、查询列名称
        String column_value = env.getProperty("data.history_column");
        String history_data_long = env.getProperty("data.history_data_long");
        String column_sql = "select column_name from information_schema.columns where TABLE_NAME='" + tableName + "'  and  COLUMN_NAME LIKE '%" + column_value + "%'";
        List<LinkedHashMap<String, Object>> columnDataList = glveMapper.getPublicItemsMapByStr(column_sql);

        // 2、 获取结果集
        StringBuffer dataSql = new StringBuffer("select top ");
        // 数据长度
        dataSql.append(history_data_long);
        if (columnDataList.size() < 1) {
            dataSql.append(" * ");
        } else {
            dataSql.append(" [时间] ");
        }

        columnDataList.forEach(map -> {
            String column_name = map.get("column_name").toString();
            dataSql.append(",[");
            dataSql.append(column_name);
            dataSql.append("]");
        });
        dataSql.append(" from dbo." + tableName + " order by [时间] desc");
        // System.out.println("=============" + dataSql.toString());
        rsDataList = glveMapper.getPublicItemsMapByStr(dataSql.toString());
        // System.out.println(dbDataList.get(0));
        if (rsDataList.size() < 1) {
            log.info("测点[" + tableName + "]下历史数据为空");
        }
        // List<Object> xAxisData = new ArrayList<>();
        // 列名数组
        // String[] columns = dbDataList.get(0).keySet().toArray(new String[0]);
        // 返回所有列数据
        return rsDataList;
    }

    /***
     * 根据qiangzhen表中的数据文件地址查询强震单条详细数据列表
     * @return
     */
    public List<LinkedHashMap<String, Object>> qiangzhenDetail(Map param, File file) {

        List<LinkedHashMap<String, Object>> rsDataList = new ArrayList<>();
        String fileName = param.get("file_path").toString();
        try {

            // 获取结果集
            LineIterator txtIteator = FileUtils.lineIterator(file, "GBK");
            final Boolean[] dataFlg = {false};

            // System.out.println("==================打印数据");
            // AtomicReference<String> ts = new AtomicReference<>("");
            Long[] ts = {0L};
            AtomicReference<String> oneDataTime = new AtomicReference<>("");
            StringBuilder headStr = new StringBuilder();
            txtIteator.forEachRemaining(at -> {
                LinkedHashMap<String, Object> lineMap = new LinkedHashMap<>();
                // 获取采样率间隔时间
                if (ts[0] == 0L) {
                    ts[0] = (long) (Double.valueOf(at.replace("t:", "").replace("s", "")) * 1000L);
                }
                // 找到空行
                if (StringUtils.isEmpty(at.trim())) {
                    dataFlg[0] = true;
                } else if (!dataFlg[0]) {
                    if (headStr.length() / 30 >= 1)
                        headStr.append("\r\n");
                    headStr.append("--->" + at);
                }
                // 找到采样率的时间

                if (StrUtil.contains(at, "绝对时间为")) {
                    String datetimeStr = at.replace("  ", " ");
                    if (StrUtil.contains(datetimeStr, "数据对应绝对时间为")) {
                        oneDataTime.set(StrUtil.subAfter(datetimeStr, "绝对时间为", false).trim());
                    } else if (StrUtil.contains(datetimeStr, "文件生成绝对时间为")) {
                        oneDataTime.set(StrUtil.subBetween(datetimeStr, "绝对时间为", "（").trim());
                    }

                    oneDataTime.set(StrUtil.sub(oneDataTime.get(), 0, StrUtil.lastIndexOfIgnoreCase(oneDataTime.get(), ".") + 4));
                    // 判断分钟少于2位加0;
                    if (StrUtil.subBetween(oneDataTime.get(), ":", ":").length() < 2) {
                        oneDataTime.set(StrUtil.replaceFirst(oneDataTime.get(), ":", ":0"));
                    }
                    // System.out.println(StrUtil.subBetween(oneDataTime.get(), " ", ":"));
                    if (StrUtil.subBetween(oneDataTime.get(), " ", ":").length() < 2) {
                        oneDataTime.set(StrUtil.replaceFirst(oneDataTime.get(), " ", " 0"));
                    }

                    String secondStr = StrUtil.sub(oneDataTime.get(),
                            StrUtil.lastIndexOfIgnoreCase(oneDataTime.get(), ":") + 1,
                            StrUtil.indexOf(oneDataTime.get(), '.'));
                    // System.out.println(secondStr);
                    if (secondStr.length() < 2) {
                        oneDataTime.set(StrUtil.replaceLast(oneDataTime.get(), ":", ":0"));
                    }
                    // 解决格式问题，'2023/03/23/ 12:41:05.168'
                    oneDataTime.set(StrUtil.replaceLast(oneDataTime.get(), "/ ", " "));

                    // 如果有往前移动时间，则偏移时间
                    String lastDatetime = StrUtil.subBetween(at, "绝对时间往回移动", "秒");
                    if (StrUtil.isNotEmpty(lastDatetime)) {
                        long number = (long) (Double.parseDouble(lastDatetime) * 1L);
                        LocalDateTime offset = LocalDateTimeUtil.offset(LocalDateTimeUtil
                                        .parse(oneDataTime.get(), DateTimeFormatter.ofPattern(formater)),
                                (~(number - 1)), ChronoUnit.SECONDS);
                        oneDataTime.set(LocalDateTimeUtil.format(offset, DateTimeFormatter.ofPattern(formater)));
                    }
                }
                // System.out.println(at + dataFlg[0]);
                if (dataFlg[0] && StringUtils.isNotEmpty(at)) {
                    // 兼容替换tab制表符;
                    String line = StringUtils.replace(at, "\t", " ");

                    // System.out.println(line);
                    String[] lineList = StringUtils.split(line, " ");
                    // x轴时间
                    lineMap.put("datetime", new String(oneDataTime.get()));
                    for (int i = 0; i < lineList.length; i++) {
                        lineMap.put("channel" + (i + 1), lineList[i]);
                    }
                    rsDataList.add(lineMap);
                    // 处理x轴对应的时间，安采样率增加间隔
                    LocalDateTime offset = LocalDateTimeUtil.offset(LocalDateTimeUtil
                                    .parse(oneDataTime.get(), DateTimeFormatter.ofPattern("yyyy/M/d HH:mm:ss.SSS")),
                            ts[0], ChronoUnit.MILLIS);
                    oneDataTime.set(LocalDateTimeUtil.format(offset, DateTimeFormatter.ofPattern(formater)));
                }
            });
            // System.out.println(rsDataList);
            txtIteator.close();
            LinkedHashMap<String, Object> headstrMap = new LinkedHashMap<>();
            headstrMap.put("headstr", headStr);
            rsDataList.add(headstrMap);
            log.info(fileName + "数据总数：" + rsDataList.size() + "条!");

        } catch (Exception e) {
            log.error("详细信息表:" + fileName + "详细信息表读取失败！", e);
        }

        // 返回所有列数据
        return rsDataList;
    }

    public static void main(String[] args) throws ParseException {
        String at = "-0.006935\t-0.002403\t -0.001142";
        // String oneDataTime = "2023/03/20 20:9:38.355";
        // String formater = "yyyy/MM/dd HH:mm:ss.SSS";
        // oneDataTime = StrUtil.sub(oneDataTime, 0, StrUtil.lastIndexOfIgnoreCase(oneDataTime, ".") + 4);
        // if (StrUtil.subBetween(oneDataTime, ":", ":").length() < 2) {
        //     oneDataTime = StrUtil.replaceFirst(oneDataTime, ":", ":0");
        // }
        // System.out.println(oneDataTime);
        // long ts = (long) (0.005 * 1000);
        // LocalDateTime offset = LocalDateTimeUtil.offset(LocalDateTimeUtil
        //                 .parse(oneDataTime, DateTimeFormatter.ofPattern(formater)),
        //         ts, ChronoUnit.MILLIS);
        // System.out.println(45 / 30);

        // AtomicReference<String> oneDataTime = new AtomicReference<>("2023/03/21 1:39:2.336");
        // // System.out.println(LocalDateTimeUtil.format(offset, DateTimeFormatter.ofPattern(formater)));
        // System.out.println(StrUtil.sub(oneDataTime.get(),
        //         StrUtil.lastIndexOfIgnoreCase(oneDataTime.get(), ":")+1,
        //         StrUtil.indexOf(oneDataTime.get(), '.')));
        long number = -10;
        System.out.println(~(number - 1));
    }

    @PostConstruct
    public void init() {
        localGsnDataList = new ArrayList<>();
        // 系统启动中。。。加载[局部地震台信息配置.xlsx]到localGsnDataList
        String excel_path = "config/局部地震台信息配置.xlsx";
        List<List<Map<String, Object>>> excelSheetList = ExcelRead.ReadExcelByRC(excel_path, 2, -1, true, "0");
        if (excelSheetList != null) {
            // =====1、找到每个测点对应的最大烈度值；
            // String sql = "SELECT RTRIM(t.[监测仪或测点编号]) as name , MAX(t.[烈度值度]) as intensity FROM qiangzhen t GROUP BY t.[监测仪或测点编号]";
            // Map<String, String> intensityMap = new HashMap();
            // double base_intensity_flag = Double.parseDouble(env.getProperty("data.base_intensity_flag"));
            //
            // glveMapper.getPublicItemsMapByStr(sql).forEach((row) -> {
            //     String instensity = row.get("intensity").toString();
            //     // 与基础烈度阈值比较
            //     if (Double.parseDouble(instensity) >= base_intensity_flag) {
            //         intensityMap.put(row.get("name").toString(), instensity);
            //     }
            // });
            // =====2、处理返回的局部台站信息列表；
            excelSheetList.get(0).forEach((map) -> {
                // 检查空值
                if (map.containsValue(null)) {
                    return;
                }

                LinkedHashMap rowMap = new LinkedHashMap<>(map);
                // 默认在线状态为1:在线
                rowMap.put("state", 0);
                // 为每条记录添加烈度值
                // rowMap.put("intensity", intensityMap.get(map.get("device_name")));
                localGsnDataList.add(rowMap);
                // fanTextmap.put(map.get("1").toString(), map.get("2").toString());
                // System.out.println("######" + rowMap + "######");
            });
        }
        log.info("局部地震台网信息测点有：【" + localGsnDataList.size() + "】条。");

    }

    @PreDestroy
    public void destroy() {
        // 系统运行结束
    }
    //
    // @Scheduled(cron = "0 0 0/2 * * ?")
    // public void testOne() {
    //     // 每2小时执行一次缓存
    //     init();
    // }
}
