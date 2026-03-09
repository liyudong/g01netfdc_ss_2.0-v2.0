package com.zcdz.connector.vertx.utils;


import cn.hutool.core.util.NumberUtil;
import cn.hutool.extra.expression.ExpressionEngine;
import cn.hutool.extra.expression.engine.jexl.JexlEngine;
import io.vertx.core.buffer.Buffer;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * byte 工具类
 *
 * @author yly
 * @date 2020-06-11
 */
public class ByteUtil {

    private ByteUtil() {
    }

    /**
     * 截取byte数组,不改变原数组<br/>
     * 简化 Arrays.copyOfRange，请注意错误的调用
     *
     * @param b      原数组
     * @param off    偏差值（索引）
     * @param length 长度
     * @return 截取后的数组
     */
    public static byte[] subByte(byte[] b, int off, int length) {
        byte[] b1 = new byte[length];
        System.arraycopy(b, off, b1, 0, length);
        return b1;
    }

    /**
     * 截取并反转数据组
     *
     * @param b      源数组
     * @param off    起始位
     * @param length 长度
     */
    public static byte[] subAndReverse(byte[] b, int off, int length) {
        byte[] bytes = subByte(b, off, length);
        byte[] data = new byte[bytes.length];
        for (int i = bytes.length - 1, j = 0; i >= 0; i--, j++) {
            data[j] = bytes[i];
        }
        return data;
    }

    /**
     * byte数组（16 bit）转 int,
     *
     * @param b byte arr
     */
    public static int toInt16(byte[] b) {
        if (b.length < 2) {
            return 0x0;
        }
        return (b[0] << 8) | (b[1] & 0xff);
    }

    /**
     * byte数组（32 bit） 转 int
     *
     * @param b byte[]
     * @return int,
     */
    public static int toInt32(byte[] b) {
        if (b.length < 4) {
            return 0x0;
        }
        return (b[0]) << 24 | (b[1] & 0xff) << 16 | (b[2] & 0xff) << 8 | (b[3] & 0xff);
    }

    /**
     * byte数组（32 bit） 转 float
     *
     * @param b byte[]
     * @return float
     */
    public static float toFloat(byte[] b) {
        if (b.length < 4) {
            return 0.0f;
        }
        return Float.intBitsToFloat(toInt32(b));
    }

    /**
     * 合并byte[]数组 （不改变原数组）
     *
     * @param byteA 数组a
     * @param byteB 数组b
     * @return 合并后的数组
     */
    public static byte[] byteMerger(byte[] byteA, byte[] byteB) {
        byte[] byteC = new byte[byteA.length + byteB.length];
        System.arraycopy(byteA, 0, byteC, 0, byteA.length);
        System.arraycopy(byteB, 0, byteC, byteA.length, byteB.length);
        return byteC;
    }

    /**
     * 16进制字符串转byte
     *
     * @param hex 16进制字符串
     * @return byte[]
     */
    public static byte[] hexStr2Byte(String hex) {
        try {
            ByteBuffer bf = ByteBuffer.allocate(hex.length() >> 1);
            for (int i = 0; i < hex.length(); i++) {
                String hexStr = hex.charAt(i) + "";
                i += 1;
                hexStr += hex.charAt(i);
                byte b = (byte) Integer.parseInt(hexStr, 16);
                bf.put(b);
            }
            return bf.array();
        } catch (Exception e) {
            return new byte[0];
        }
    }

    /**
     * CRC16 编码
     *
     * @param bytes 编码内容
     * @return 编码结果, 【低位，高位】
     */
    public static byte[] crc16(byte[] bytes, int count) {
        int poly = 0xA001;
        int res = 0xffff;
        for (int i = 0; i < count; i++) {
            res = res ^ (bytes[i] & 0xff);
            for (int j = 0; j < 8; j++) {
                res = (res & 0x0001) == 1 ? (res >> 1) ^ poly : res >> 1;
            }
        }
        return new byte[]{
                (byte) (res & 0x00FF),
                (byte) ((res & 0xFF00) >> 8)
        };
    }

    /**
     * 翻转16位的高八位和低八位字节
     *
     * @param src 翻转数字
     * @return 翻转结果
     */
    public static int revert(int src) {
        int lowByte = (src & 0xFF00) >> 8;
        int highByte = (src & 0x00FF) << 8;
        return lowByte | highByte;
    }

    /**
     * byte[] 数组转string
     *
     * @param bytes
     * @return
     */
    public static String toString(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(bytes.length);
        String sTemp;
        for (byte aByte : bytes) {
            sTemp = Integer.toHexString(0xFF & aByte);
            if (sTemp.length() < 2) {
                sb.append(0);
            }
            sb.append(sTemp.toUpperCase());
        }
        return sb.toString();
    }

    public static String strTo16(String s) {
        String str = "";
        for (int i = 0; i < s.length(); i++) {
            int ch = (int) s.charAt(i);
            String s4 = Integer.toHexString(ch);
            str = str + s4;
        }
        return str;
    }

    public static String hexStringToString(String s) {
        if (s == null || s.equals("")) {
            return null;
        }
        s = s.replace(" ", "");
        byte[] baKeyword = new byte[s.length() / 2];
        for (int i = 0; i < baKeyword.length; i++) {
            try {
                baKeyword[i] = (byte) (0xff & Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        try {
            s = new String(baKeyword, "UTF-8");
            new String();
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        return s;
    }

    private static int[] crc16_table = {0, 32773, 32783, 10, 32795, 30, 20, 32785,
            32819, 54, 60, 32825, 40, 32813, 32807, 34,
            32867, 102, 108, 32873, 120, 32893, 32887, 114,
            80, 32853, 32863, 90, 32843, 78, 68, 32833,
            32963, 198, 204, 32969, 216, 32989, 32983, 210,
            240, 33013, 33023, 250, 33003, 238, 228, 32993,
            160, 32933, 32943, 170, 32955, 190, 180, 32945,
            32915, 150, 156, 32921, 136, 32909, 32903, 130,
            33155, 390, 396, 33161, 408, 33181, 33175, 402,
            432, 33205, 33215, 442, 33195, 430, 420, 33185,
            480, 33253, 33263, 490, 33275, 510, 500, 33265,
            33235, 470, 476, 33241, 456, 33229, 33223, 450,
            320, 33093, 33103, 330, 33115, 350, 340, 33105,
            33139, 374, 380, 33145, 360, 33133, 33127, 354,
            33059, 294, 300, 33065, 312, 33085, 33079, 306,
            272, 33045, 33055, 282, 33035, 270, 260, 33025,
            33539, 774, 780, 33545, 792, 33565, 33559, 786,
            816, 33589, 33599, 826, 33579, 814, 804, 33569,
            864, 33637, 33647, 874, 33659, 894, 884, 33649,
            33619, 854, 860, 33625, 840, 33613, 33607, 834,
            960, 33733, 33743, 970, 33755, 990, 980, 33745,
            33779, 1014, 1020, 33785, 1000, 33773, 33767, 994,
            33699, 934, 940, 33705, 952, 33725, 33719, 946,
            912, 33685, 33695, 922, 33675, 910, 900, 33665,
            640, 33413, 33423, 650, 33435, 670, 660, 33425,
            33459, 694, 700, 33465, 680, 33453, 33447, 674,
            33507, 742, 748, 33513, 760, 33533, 33527, 754,
            720, 33493, 33503, 730, 33483, 718, 708, 33473,
            33347, 582, 588, 33353, 600, 33373, 33367, 594,
            624, 33397, 33407, 634, 33387, 622, 612, 33377,
            544, 33317, 33327, 554, 33339, 574, 564, 33329,
            33299, 534, 540, 33305, 520, 33293, 33287, 514};

    public static byte[] _crc16(byte[] data, int size) {
        int crc = 0;
        int j = 0;
        for (int i = 0; i < size; i++) {
            crc = (crc << 8) ^ crc16_table[(crc >>> 8) ^ (data[j++] & 0xff)];
            crc = crc & 0xffff;
        }
        return new byte[]{
                (byte) (crc & 0x00FF),
                (byte) ((crc & 0xFF00) >> 8)
        };
    }

    /**
     * @author: liuhaochen
     * @Description: 使用commons的jexl可实现将字符串变成可执行代码的功能
     * @date:2016年3月21日 下午1:45:13
     */
    // public static Object convertToCode(String jexlExp, Map<String, Object> map) {
    //     JexlEngine jexl = new JexlEngine();
    //     Expression e = jexl.createExpression(jexlExp);
    //     JexlContext jc = new MapContext();
    //     for (String key : map.keySet()) {
    //         jc.set(key, map.get(key));
    //     }
    //     if (null == e.evaluate(jc)) {
    //         return "";
    //     }
    //     return e.evaluate(jc);
    // }

    /**
     * @author: liuhaochen
     * @Description: 使用commons的jexl可实现将字符串变成可执行代码的功能
     * @date:2016年3月21日 下午1:45:13
     */
    public static BigDecimal convertToCodeFn(String expression, Map<String, Object> param) {
        if (param == null) {
            param = new HashMap<>();
        }
        // 给代码中的Decimal实例化对象
        param.put("decimal", BigDecimal.class);
        // for (String key : param.keySet()) { }
        ExpressionEngine engine = new JexlEngine();
        // 执行代码
        Object res = engine.eval(expression, param);
        if (null == res) {
            return new BigDecimal(0);
        }
        return new BigDecimal(res.toString());
    }

    /**
     * 求值（最大、最小、平均、总数、均方根）
     *
     * @param list
     * @return
     */
    public static Map<String, Object> calc(List<BigDecimal> list, String key) {

        Map<String, Object> retMap = new LinkedHashMap<>();

        if (list != null && list.size() > 0) {
            BigDecimal min = list.get(0);
            BigDecimal max = list.get(0);
            BigDecimal sum = BigDecimal.ZERO;
            BigDecimal sum2 = BigDecimal.ZERO;
            BigDecimal rms = BigDecimal.ZERO;   // 均方根
            BigDecimal ave;
            for (int i = 0; i < list.size(); i++) {
                if (min.compareTo(list.get(i)) > 0) {
                    min = list.get(i);
                }
                if (max.compareTo(list.get(i)) < 0) {
                    max = list.get(i);
                }
                sum = sum.add(list.get(i));
                sum2 = sum2.add(list.get(i).pow(2));
            }
            ave = NumberUtil.div(sum, list.size(), 13);
            rms = BigDecimal.valueOf(Math.sqrt(NumberUtil.div(sum2, list.size(), 13).doubleValue()));
            retMap.put(key + "_min", min);
            retMap.put(key + "_max", max);
            retMap.put(key + "_ave", ave);
            retMap.put(key + "_sum", sum);
            retMap.put(key + "_square", rms);
        }
        return retMap;
    }

    public static void main(String[] args) {
        System.out.println(4*4-10);
        String a =  "02 00 0C 00 00 02 5F 22 09 09 08 00 03 11 00 00 00 2D 16 00 00 00 00 00 02 54 28 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 7E 6F ".replaceAll(" ","");
        System.out.println(ByteUtil.hexStringToString(Buffer.buffer(a).toString(Charset.forName("GB2312"))));

        // BigDecimal a = ByteUtil.convertToCodeFn("res=new(decimal,2157.6).pow(2).subtract(new(decimal,{}).divide(new(decimal,10),1,1).pow(2)).divide(new(decimal,1000),6,1).multiply(new(decimal,0.5))",null);
        // System.out.println("a="+a);
        // BigDecimal res1 = FormulaUtil.getVTN_Yingbian(new BigDecimal(2157.6), new BigDecimal(0.5), new BigDecimal(2163.0));
        // System.out.println(res1);

        // String msgHead16 = "020302FFF8BC360303020000C184040302000074440503020000498406030200000D840703020000304408030200006445";
        // List<String> code16List = new ArrayList<>();
        // String first = StrUtil.sub(msgHead16, 0, 14);
        // code16List.add(first);
        // // 按字符串截取，是否包含结束标记
        // String after = StrUtil.subAfter(msgHead16, first, false);
        // System.out.println(first);
        // System.out.println(after);
        // BigDecimal a = new BigDecimal(100).setScale(1);
        // System.out.println(a);

        // String data1="010302000B";
        // String data1 = "0001";
        // System.out.println(ByteUtil.strTo16(data1));
        // String bf = Buffer.buffer(data1).toString(Charset.forName("utf-8")
        // // BigDecimal b = new BigDecimal(data1);b.toBigInteger();
        // int a = Integer.parseInt(data1, 16);
        // System.out.println(a);
        // System.out.println(ByteUtil.hexStringToString(data1));


    }

}