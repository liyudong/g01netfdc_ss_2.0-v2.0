**目录**

[toc]
> 本项目基于Base Data进行搭建，在Base Data基础上进行功能构建、数据连接。

## 一、项目概述

&ensp;&ensp;&ensp;&ensp;纯websocket监听mqtt实时数据，需与客户端软件打开前提下，已标准json格式订阅客户端发送的mqtt数据。

* 演示地址: [http://localhost:8888
* 账号:admin
* 密码:!admin@lhc

> 演示环境没有删除、修改权限权限。

## 二、系统设计

### 2.1 设计目标

1. 显示机组的运行数据，
2. 显示风电机组的运行状态。
3. 显示各机组运行过程中发生的波形。

## 2.2 系统设计原则

1. 可扩展性—系统的设计上一方面要全面满足当前环境下的需求及未来一段时间的应用需求，另一方面要能方便地进行功能扩展，可灵活增添删减功能模块。
2. 从技术发展角度和用户需求来看，软件结构本身应能与其它应用系统集成，做到信息共享和资源共享。

## 三、菜单设计

全部可插拔配置化

### 3.1.主页监测点

## 四、系统功能

## 五、说明

本项目引用Base Data，在Base Data基础上进行功能构建、数据连接。
> 基于SpringBoot的权限管理系统 易读易懂、界面简洁美观。 核心技术采用Spring、MyBatis、Shiro没有任何其它重度依赖。直接运行即可用。

## 六、软件安装

> 按示意图顺序安装软件或解压软件。<br/>
> 注意安装mysql5.7.34版本数据库，安装server服务及自带的workbench客户端备用

![image](http://192.168.0.111/liuhaochen/zcdz_chart_monit_web/-/raw/master/data-admin/src/main/resources/static/img/%E8%BD%AF%E4%BB%B6%E5%AE%89%E8%A3%85%E9%A1%BA%E5%BA%8F%E7%A4%BA%E6%84%8F%E5%9B%BE.png)

## 七、发布服务安装

> 需要把【config】和jar包复制到一个目录下，准备好ico。<br/>
> 通过exe4j把项目打成exe安装程序
> 用rar把所有所需文件创建成自解压格式，方便一键解压

## 八、执行启动程序

> 修改application-druid.yml文件配置数据库名称用户密码，直接启动程序
> 准备好风机参数说明配置
> 点击exe启动程序。linux下直接java -jar XXX.jar
> 首次启动会检查数据库是否有base表，没有则调用bat执行初始化数据库脚本

![image](http://192.168.0.111/liuhaochen/zcdz_chart_monit_web/-/raw/master/data-admin/src/main/resources/static/img/%E9%83%A8%E7%BD%B2%E9%A1%B9%E7%9B%AE%E7%BB%93%E6%9E%84%E5%9B%BE.png)

## 九、联系

* qq: 290733364
* wechat：liu_haochen
  ![image](http://192.168.0.111/liuhaochen/zcdz_chart_monit_web/-/raw/master/data-admin/src/main/resources/static/img/liu_haochen_weixin.jpg)
## 十、 修改记录
### 2023/12/31
数据库bolt_init_record表增加current_distance距离字段
修改螺栓转动时计算距离的逻辑。
逻辑如下：
>#### 1.首先假设在每次采集间隔内，螺栓不会转动180°
> #### 上值在0-180内，上值在181-360内区别处理,划分左右两个圆
> #### 现值在左边则为负值，在右边则为正值。记录当前值,左右区分根据上值，例如上值
> #### 为5则以5-185作为直径，划分左右两个半圆
> #### 3.依次类推，把计算后的值累计起来，作为当前距离初始值的距离。
> #### 4. 当前距离，上值放入内存和数据库中，初始化程序需要
### 2023/01/24
## 1 
BoltProcessDataServiceImpl修改设置参数类型 为double,long,如果为空值时，设置为null
## 2
修改螺栓页面显示内存问题
修改记录
>#### 1.index.html修改 zTree初始化为空，在每一次更新时，销毁数据，并重新根据数据建立树
>#### 2.修改 bolt-pl-v2,增加resourceFilterMap,处理filter 复用
## 3
增加性能监控日志
增加配置 performance_enable: true
增加监测CPU 内存的情况