package com.zcdz.connector.vertx.utils;

import cn.hutool.core.util.StrUtil;
import io.vertx.core.json.JsonObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.List;

/**
 * 统一处理需要二次计算的函数公式算法工具
 */
public class FormulaUtil {
    private static final Logger logger = LogManager.getLogger(FormulaUtil.class);
    private JsonObject resData;
    private JsonObject config;

    /**
     * 传感器复杂算法工具
     *
     * @param resData 最终数据值
     * @param config  端口下的参数集合
     */
    public FormulaUtil(JsonObject resData, JsonObject config) {
        this.resData = resData;
        this.config = config;
    }

    /**
     * 启动处理，执行需要二次计算的函数公式入口；
     */
    public void start() {
        // 1、VTN_应变计二次计算算法
        this.getVTN_Yingbian();
    }

    /***
     *1、VTN_应变计二次计算算法(温度补偿应变值计算)
     * @return
     */
    private void getVTN_Yingbian() {

        String[] joinChlNum = {"9+10", "11+12", "13+14"};
        for (int i = 0; i < joinChlNum.length; i++) {
            List<String> num = StrUtil.split(joinChlNum[i], "+");
            if (StrUtil.isNotEmpty(resData.getString(num.get(0))) && StrUtil.isNotEmpty(resData.getString(num.get(1)))) {
                BigDecimal a = new BigDecimal(resData.getString(num.get(0)));
                BigDecimal b = new BigDecimal(resData.getString(num.get(1)));
                resData.put(num.get(0), a.add(b).setScale(6, RoundingMode.DOWN));
            }
        }

    }

    public static void main(String[] args) {
        BigInteger bigInt10 = new BigInteger(String.valueOf(""), 16);
        System.out.println(bigInt10);
        String remainStr = "0203028C7099600303026299288E040302709F11EC0503020097082A0603022169D5FA0703026E6C1C090B030234703761010320540652EF544B000000000000000000000000000000000000000000000000000069650103280000000000000000000000000000000000000000000000000000000000000000010400FE00FF270FA186";
        String firstCode = "090302";
        String data = StrUtil.sub(remainStr, 0, 0);
        System.out.println(StringUtils.indexOf(remainStr, firstCode));
        System.out.println(remainStr.length());
        System.out.println(StrUtil.indexOfIgnoreCase(remainStr, firstCode));
        System.out.println(data);
    }
}
