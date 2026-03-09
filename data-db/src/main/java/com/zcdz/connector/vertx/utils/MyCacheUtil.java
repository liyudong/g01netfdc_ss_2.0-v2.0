package com.zcdz.connector.vertx.utils;

import cn.hutool.cache.CacheUtil;
import cn.hutool.cache.impl.TimedCache;
import io.vertx.core.AsyncResult;

/**
 * 缓存工具类
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/22 10:49
 **/
public class MyCacheUtil {

    public static TimedCache<Object, Object> timedCache;

    static {
        timedCache = CacheUtil.newTimedCache(0L);
    }

    public static boolean containsKey(String k){
        return timedCache.containsKey(k);
    }

    public static void add(String k, Object v){
        timedCache.put(k, v);
    }

    public static void add(String k, Object v, long timeout){
        timedCache.put(k, v, timeout);
    }

    public static Object get(String k){
        return timedCache.get(k);
    }

    public static void remove(String k){
        timedCache.remove(k);
    }

    public static void clear(){
        timedCache.clear();
    }



    /**
     * 把VerticleID添加到缓存，方便销毁verticle
     * @author guoyuankun
     * @date 2022/9/27 16:11
     * @param asyncResult
     **/
    public static void addVerticleId(AsyncResult<String> asyncResult){
        if(asyncResult.succeeded()){
            if(MyCacheUtil.containsKey("reloadDeploymentID")){
                String verticleIds = (String)MyCacheUtil.get("reloadDeploymentID");
                verticleIds = verticleIds + asyncResult.result() + ",";
                MyCacheUtil.add("reloadDeploymentID", verticleIds);

                System.out.println("update=====reloadDeploymentID：" + verticleIds);
            }else {
                String verticleIds = asyncResult.result() + ",";
                MyCacheUtil.add("reloadDeploymentID", verticleIds);

                System.out.println("add=====reloadDeploymentID：" + verticleIds);
            }
        }
    }


}
