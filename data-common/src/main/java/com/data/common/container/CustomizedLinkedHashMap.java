package com.data.common.container;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author liyudong
 * @version 1.0
 * @description 自定义hashmap
 * @date 2023/10/24 16:29:13
 */
public class CustomizedLinkedHashMap <K, V> extends LinkedHashMap<K, V> {
    private static final long serialVersionUID = 1008419524238109601L;
    private final int maxSize;
    public CustomizedLinkedHashMap(int maxSize) {
        // 使用0.75作为负载因子以触发删除策略
        super(maxSize, 0.75f, true);
        this.maxSize = maxSize;
    }
    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maxSize;
    }
}
