package com.data.common.bean.device.bolt;

import lombok.Data;

import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

/**
 * @author liyudong
 * @version 1.0
 * @description 延迟请求对象
 * @date 2023/10/15 11:43:37
 */
@Data
public class DelayRequest<T>  implements Delayed {
    /**
     *
     */
    private T sourceObj;
    private Long    activeTime;
    public  DelayRequest(T sourceObj,Long delayTime){
        this.sourceObj = sourceObj;
        /**
         * 延迟时间，单位ms
         */
        activeTime = delayTime;
    }
    @Override
    public long getDelay(TimeUnit unit) {
        long d = unit.convert(activeTime - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
        return d;
    }

    @Override
    public int compareTo(Delayed o) {

        long d = getDelay(TimeUnit.MILLISECONDS) - o.getDelay(TimeUnit.MILLISECONDS);

        return (d == 0) ? 0 : ((d > 0) ? 1 : -1);

    }
}
