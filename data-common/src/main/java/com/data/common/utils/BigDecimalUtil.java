package com.data.common.utils;

import java.math.BigDecimal;

public class BigDecimalUtil {
	private BigDecimalUtil() {

	}
	/**
	 * 加法
	 * @param v1
	 * @param v2
	 * @return
	 */
	public static BigDecimal add(double v1,double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.add(b2);
	}
	/**
	 * 减法
	 * @param v1
	 * @param v2
	 * @return
	 */
	public static BigDecimal sub(double v1,double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.subtract(b2);
	}
	/**
	 * 乘法
	 * @param v1
	 * @param v2
	 * @return
	 */
	public static BigDecimal mul(double v1,double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.multiply(b2);
	}
	/**
	 * 除法
	 * @param v1
	 * @param v2
	 * @return
	 */
	public static BigDecimal div(double v1,double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.divide(b2,2,BigDecimal.ROUND_HALF_UP);//四舍五入,保留两位小数
	}

	/**
	 * 比较
	 * @param v1
	 * @param v2
	 * @return
	 */
	public static int compareTo(double v1, double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.compareTo(b2);
	}

	/**
	 * 计算螺栓松动角度值
	 * @author guoyuankun
	 * @date 2022/10/14 14:30
	 * @param f     螺栓松动传感器角度值
	 * @param f1    上次重置时保存的抵消角度值
	 * @return java.lang.Number     真实角度值
	 **/
	public static float calcRnum(float f, float f1){
		float rnum = 360L + f - f1;
		return rnum >= 360L ? (rnum - 360L) : rnum;
	}

	public static void main(String[] args) {
		float f = 200;
		float f1 = 150;
		System.out.println("螺栓角度值：" + f + ", 上次抵消角度值：" + f1 + ", 真实角度值：" + calcRnum(f, f1));
	}

}