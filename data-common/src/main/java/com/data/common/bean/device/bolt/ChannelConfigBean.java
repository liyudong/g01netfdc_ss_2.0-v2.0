package com.data.common.bean.device.bolt;

import com.data.common.bean.device.DeviceModel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayDeque;

/**
 * 通道对象
 *
 * @author liyudong
 */
@Data
public class ChannelConfigBean   implements java.io.Serializable,DeviceModel{


    private static final long serialVersionUID = 5574470364697153174L;
    private  transient  int id;
    private transient  int index;
    /**
     * 通道地址
     */
    private Integer address;
    /**
     * 通道号
     */
    private Integer addressNum;
    /**
     * 通道初始值
     */
    private Integer initial;
    /**
     * 补码标志
     */
    private Integer complementFlag;
    /**
     * 产品类型
     */
    private Integer type;
    /**
     * 单位
     */
    private String unit;
    private Integer in;
    private Integer to;
    /**
     * 螺栓名称
     */
    private Integer name;
    /**
     * 采集时间
     */
    private long gatherTime;
    /**
     * 采集完成时间
     */
    private long gatherFinishedTime;
    /**
     * 采集 数据
     */
    private byte[] gatherData;
    /**
     * 结果 数据
     */
    private BigDecimal resData;
    /**
     * 原值 减去基准之前的值
     */
    private BigDecimal originResData;
    /**
     * 设备IP
     */

    private String ip;
    /**
     * 设备编码
     */
    private String deviceCode;
    /**
     *缓存最近五次值；内存对象
     */
    private  ArrayDeque<BigDecimal> queue = new ArrayDeque<>(5);
    /**
     * 缓存三次连续的异常值
     */
    private ArrayDeque<BigDecimal> errorQueue = new ArrayDeque<>(3);

    /**
     * 最新的加入队列
     * @param bigDecimal
     */
    public synchronized void addArrayDeque(BigDecimal bigDecimal){
        if(queue.size()>=5){
            queue.removeFirst();

        }
        if(bigDecimal==null){
            bigDecimal = new BigDecimal("-1");
        }
        queue.add(bigDecimal);
    }
    public   BigDecimal getValueFromDeque(){
        Object[] array = queue.stream().toArray();
        for(int i=0;i<array.length;i++){
            if(((BigDecimal)array[i]).compareTo(new BigDecimal("-1"))!=0){
                return (BigDecimal)array[i];
            }
        }
        return null;
    }
  public String displayQueueContent(){
        StringBuffer sb = new StringBuffer();
        sb.append("队列长度：");
        sb.append(queue.size());


        return sb.toString();
  }
    @Override
    public String getHandle() {
        return "";
    }

    @Override
    public String getDeviceMode() {
        return "";
    }

    @Override
    public void closeSelf() {

    }

    @Override
    public void executeInitCommand(Long address) {

    }

    @Override
    public int getInterval() {
        return 0;
    }

    @Override
    public void task() {

    }

    @Override
    public String ip() {
        return null;
    }

    @Override
    public int port() {
        return 0;
    }

    @Override
    public String mode() {
        return null;
    }

    @Override
    public String name() {
        return null;
    }

    @Override
    public int channelCount() {
        return 0;
    }

}


