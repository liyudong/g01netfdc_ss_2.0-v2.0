package com.data.bolt.device.service.impl;

import com.data.bolt.bean.BoltStatusStatisticBean;
import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.device.bean.ChannelStatusBean;
import com.data.bolt.device.service.DeviceService;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.FanServiceInf;
import com.data.bolt.fan.service.ICustomerFanService;
import com.data.common.bean.common.SqlParamBean;
import com.data.common.bean.common.TreeNode;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.enums.WarnColorEnums;
import com.data.sqlserver.DatabaseOperationInf;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备实现类
 * @date 2023/10/31 15:27:22
 */
@Slf4j
@Service("system_device_service")
public class DeviceServiceImpl implements DeviceService {
    @Autowired
    private ICustomerFanService fanService;
    @Autowired
    private ICustomerProjectService projectService;
    @Autowired
    private ProjectConfigInf projectConfigService;
    @Autowired
    private DatabaseOperationInf dataBaseService;
    @Autowired
    private FanServiceInf deviceFanService;

    /**
     * 有采集仪的项目排在最前面
     * 剩余的项目按照ID排序
     * 有采集仪的风机排在最前面
     * 剩余的风机按照ID排序
     *
     * @return
     */
    @Override
    public List<TreeNode> deviceTree() {


        try {


            DataConfigBean config = projectConfigService.getConfigBean();
            List<BoltDeviceInstance> deviceList = config.getDeviceList();
            Set<Long> projectIdSet = new LinkedHashSet<Long>();
            Set<Long> fanIdSet = new LinkedHashSet<Long>();

            //获取所有项目列表
            List<CustomerProject> projectList = projectService.selectAll();
            projectList.sort((a, b) -> {
                return a.getId().compareTo(b.getId());
            });
            //形成项目MAP
            Map<Long, CustomerProject> projectMap = new HashMap<>();
            projectList.forEach(a -> {
                projectMap.put(a.getId(), a);
            });

            //获取所有风机列表,并排序
            List<CustomerFan> fanList = fanService.selectCustomerFanList(new CustomerFan());


            //风机MAP
            Map<Long, CustomerFan> fanMap = new LinkedHashMap<>();

            fanList.forEach(a -> {
                fanMap.put(a.getId(), a);

            });
            deviceList.sort((a, b) -> {
                return a.getId() - b.getId();

            });

            deviceList.forEach(a -> {
                fanIdSet.add(a.getFanId());
                if( fanMap.get(a.getFanId())!=null){
                    fanMap.get(a.getFanId()).getDeviceList().add(a);
                    projectIdSet.add(fanMap.get(a.getFanId()).getProId());
                }



            });


            //再加入所有的项目ID,有采集仪的排在前面
            projectList.forEach(a -> {
                projectIdSet.add(a.getId());
            });
            //风机排序
            fanList.forEach(a->{
                fanIdSet.add(a.getId());
            });
            Map<Long, List<CustomerFan>> fanListMap = new HashMap<>();
            fanIdSet.forEach(a->{
                CustomerFan fan = fanMap.get(a);
                if(fan!=null){
                    if(fanListMap.get(fan.getProId())==null){
                        List<CustomerFan> innerList = new ArrayList<>();
                        innerList.add(fan);
                        fanListMap.put(fan.getProId(),innerList);
                    }else{
                        List<CustomerFan> innerList = fanListMap.get(fan.getProId());
                        innerList.add(fan);
                    }
                }

            });
            //开始建立树
            return makeTree(projectIdSet, projectMap, fanListMap);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * 构件树，设置颜色，数值
     *
     * @param projectMap   项目map
     * @param projectIdSet 项目key排序
     * @param fanListMap   项目下的风机列表，风机包含设备列表
     * @return
     */
    private List<TreeNode> makeTree(Set<Long> projectIdSet, Map<Long, CustomerProject> projectMap, Map<Long, List<CustomerFan>> fanListMap) {
        List<TreeNode> rootList = new ArrayList<>();
        projectIdSet.forEach(a -> {
            CustomerProject project = projectMap.get(a);

            TreeNode projectTree = new TreeNode();
            projectTree.setName(project.getProName());
            projectTree.setId(projectTree.getId());
            projectTree.setType("project");
            //默认灰色
            projectTree.setDisplayColorAndIcon("grey");
            rootList.add(projectTree);
            List<CustomerFan> fanList = fanListMap.get(a);
            long projectGreyCount = 0;
            long projectRedCount = 0;
            long projectYellowCount = 0;
            long deviceCount = 0;
            if (fanList != null && !fanList.isEmpty()) {
                List<TreeNode> fanChildNodes = new ArrayList<>();
                projectTree.setChildren(fanChildNodes);
                //设备列表多的放在前面
                fanList.sort((aa, bb) -> {
                    return bb.getDeviceList().size() - aa.getDeviceList().size();
                });
                for (int j = 0; j < fanList.size(); j++) {
                    CustomerFan f = fanList.get(j);
                    long fanGreyCount = 0;
                    long fanRedCount = 0;
                    long fanYellowCount = 0;

                    TreeNode fanTreeNode = new TreeNode();
                    fanTreeNode.setId(f.getId());
                    fanTreeNode.setName(f.getFanName());

                    fanTreeNode.setType("fan");
                    fanChildNodes.add(fanTreeNode);

                    //设置默认图片

                    fanTreeNode.setIcon("../css/bolt/ztree/img/diy/fj-close.png");
                    fanTreeNode.setIconClose("../css/bolt/ztree/img/diy/fj-close.png");
                    fanTreeNode.setIconOpen("../css/bolt/ztree/img/diy/fj-open.png");
                    //没有任何设备时
                    if (f.getDeviceList() == null || f.getDeviceList().isEmpty()) {
                        fanTreeNode.setDisplayColorAndIcon("grey");
                        fanTreeNode.setIcon("../css/bolt/ztree/img/diy/fj-close1.png");
                        fanTreeNode.setOpen(false);

                    } else {
                        //遍历采集仪
                        List<TreeNode> deviceChildNodes = new ArrayList<>();
                        fanTreeNode.setChildren(deviceChildNodes);
                        List<BoltDeviceInstance> deviceList = f.getDeviceList();
                        deviceCount = deviceCount+deviceList.size();
                        //检查单个采集下的红黄灰的数目，并累计起来
                        for (int i = 0; i < deviceList.size(); i++) {
                            BoltDeviceInstance device = deviceList.get(i);
                            TreeNode deviceTreeNode = new TreeNode();
                            deviceTreeNode.setId(device.getId());
                            deviceTreeNode.setDeviceCode(device.getDeviceCode());
                            deviceTreeNode.setName(device.getChannelName());
                            deviceTreeNode.setIcon("../css/bolt/ztree/img/diy/s-open.png");
                            deviceTreeNode.setDisplayColorAndIcon("green");


                            deviceTreeNode.setType("device");
                            deviceChildNodes.add(deviceTreeNode);
                            //判断device颜色
                            List<ChannelStatusBean> resultList =  deviceFanService.getChannelStatus("["+project.getProName() + "_" + f.getFanName() + "_" + device.getChannelName()+"]", device.getChannelList());
                            BoltStatusStatisticBean statistic =  deviceFanService.statisticData(resultList);


                            if (resultList == null || resultList.isEmpty()) {
                                log.info("此采集下无任何数据");
                            } else {
                                WarnColorEnums enumColor = judgeFanLastFiveMinutesData(statistic);
                                if(enumColor!=null){
                                    switch (enumColor) {
                                        case GREY:
                                            projectGreyCount++;
                                            fanGreyCount++;
                                            deviceTreeNode.setDisplayColorAndIcon("grey");
                                            break;
                                        case RED:
                                            fanRedCount++;
                                            projectRedCount++;
                                            deviceTreeNode.setDisplayColorAndIcon("red");
                                            break;
                                        case YELLOW:
                                            fanYellowCount++;
                                            projectYellowCount++;
                                            deviceTreeNode.setDisplayColorAndIcon("yellow");
                                            break;
                                        case GREEN:
                                            deviceTreeNode.setDisplayColorAndIcon("green");
                                            break;
                                        default:
                                            break;
                                    }
                                }

                            }
                        }
                        if(fanRedCount>0){
                            fanTreeNode.setDisplayColorAndIcon("red");
                        }else if(fanYellowCount>0){
                            fanTreeNode.setDisplayColorAndIcon("yellow");
                        }else if(fanGreyCount>0){
                            fanTreeNode.setDisplayColorAndIcon("grey");
                        }else{
                            if(deviceCount>0){
                                fanTreeNode.setDisplayColorAndIcon("green");
                            }

                        }

                    }





                }

                if(projectRedCount>0){
                    projectTree.setDisplayColorAndIcon("red");
                }else if(projectYellowCount>0){
                    projectTree.setDisplayColorAndIcon("yellow");
                }else if(projectGreyCount>0){
                    projectTree.setDisplayColorAndIcon("grey");
                }else{
                    if(deviceCount>0){
                        projectTree.setDisplayColorAndIcon("green");
                    }


                }

            } else {
                //没有任何风机时
                projectTree.setDisplayColorAndIcon("grey");
                projectTree.setIcon("../css/bolt/ztree/img/diy/p-close1.png");
                projectTree.setOpen(false);
            }





        });
        return rootList;
    }


    private  WarnColorEnums judgeFanLastFiveMinutesData(BoltStatusStatisticBean statistic) {




        if(statistic.getRedCount()>0){
            return WarnColorEnums.RED;
        }
        if(statistic.getYellowCount()>0){
            return WarnColorEnums.YELLOW;

        }
        if(statistic.getOffCount()>0){
            return WarnColorEnums.GREY;
        }

        return WarnColorEnums.GREEN;

    }
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    /**
     * 此方法废弃
     * @param tableName
     * @param size
     * @return
     *
     */
    @Deprecated
    @Override
    public Map<String, Object> top(String tableName,int size) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime fiveMinutesBefore = now.minusMinutes(5);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        String fiveMinutesBeforeStr = df.format(fiveMinutesBefore);
        String sql = "SELECT TOP 1 * FROM " + tableName +" where 时间>'"+fiveMinutesBeforeStr+"'";;

        List<Map<String, Object>> resultList = executeSql(sql, null);
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        }

        return null;
    }

    @Override
    public List<Map<String, Object>> last24Hours(String tableName,int size) {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime yesterday = now.minusDays(1);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        String yesterdayStr = df.format(yesterday);
        String sql = "SELECT  * FROM " + tableName +" where 时间>'"+yesterdayStr+"'";
        //过去24小时的记录
        return  executeSql(sql, null);


    }

    @Override
    public void executeSqlNoReturn(String sql, List<SqlParamBean> params) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        try (
                SqlSession session = sqlSessionFactory.openSession();
                Connection con = session.getConnection();
                PreparedStatement statement = con.prepareStatement(sql);


        ) {
            if (params != null) {
                for (int i = 0; i < params.size(); i++) {
                    statement.setObject(i + 1, params.get(i));
                }
            }

            statement.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Map<String, Object>> executeSql(String sql, List<SqlParamBean> params) {

        log.info("{}",sql);
        List<Map<String, Object>> resultList = new ArrayList<>();
        try (
                SqlSession session = sqlSessionFactory.openSession();
                Connection con = session.getConnection();
                PreparedStatement statement = con.prepareStatement(sql);


        ) {
            if (params != null) {
                for (int i = 0; i < params.size(); i++) {
                    statement.setObject(i + 1, params.get(i));
                }
            }
            try (ResultSet rs = statement.executeQuery()) {
                ResultSetMetaData metaRowData = rs.getMetaData();
                int columnCount = metaRowData.getColumnCount();
                Map<Integer, String> colummMap = new HashMap<>();
                for (int i = 0; i < columnCount; i++) {
                    colummMap.put(i, metaRowData.getColumnName(i + 1));
                }
                while (rs.next()) {
                    Map<String, Object> dataMap = new HashMap<>();
                    resultList.add(dataMap);
                    colummMap.forEach((k, v) -> {
                        try {

                            dataMap.put(v, rs.getObject(v));
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultList;
    }

    @Override
    public List<Map<String, Object>> lastTop5Past5Minutes(String tableName) {

        if(exitsTable(tableName)){
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime fiveMinutesBefore = now.minusMinutes(5);
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            String fiveMinutesBeforeStr = df.format(fiveMinutesBefore);
            String sql = "SELECT  top 1 * FROM " + tableName +" where 时间>'"+fiveMinutesBeforeStr+"' order by 时间  desc";;

            return  executeSql(sql, null);
        }
        return new ArrayList<>();

    }
}
