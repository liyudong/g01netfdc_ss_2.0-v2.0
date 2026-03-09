package com.zcdz.connector.vertx.utils;

import java.math.BigDecimal;

/*
B为经度；L为纬度，H为海拔米
function Result=BLH_XYZ(B,L,H)
%transform the (B L H) into (X Y Z) under the WGS84 coordinate system
%by bofeng Li 25/8/2006

AE_WGS84=6378137.0;       % Major axis of the WGS84 ellipsoid
Alfa_WGS84=298.257223563; %1 over flattening  of the WGS 84 ellipsoid

e2=0.00669437999013;
B=B*3.14/180;  %转换为弧度；
L=L*3.14/180；转换为弧度；
N=AE_WGS84/sqrt(1.0-e2*sin(B)*sin(B));
TmpV=N+H;
Result.X=TmpV*cos(B)*cos(L);
Result.Y=TmpV*cos(B)*sin(L);
Result.Z=(N*(1-e2)+H)*sin(B);
 */
public class GnssUtil {
    private static final double AE_WGS84 = 6378137.0;
    private static final double e2 = 0.00669437999013;
    private static double rad(double d){
        return d * Math.PI / 180.0;
    }
    public static double[] gen_xyz(double lat,double lon, double hi) {
        double res[] = new double[3];
        // 经度
        double B = rad(lat);
//        System.out.println(("+BBBBBBBBBBBBBBBBBBB=++++++++++")+B);
        double L = rad(lon);
//        System.out.println(("+LLLLLLLLLLLLLLLLLL========++++++++++")+L);
        double N=AE_WGS84/Math.sqrt(1.0-e2*Math.sin(B)*Math.sin(B));
//        System.out.println("+NNNNNNNNNNNNNNNNNNNNNn========++++++++++"+N);
        double TmpV = N + hi;
//        System.out.println("+TmpV+++++++TmpVLL========++++++++++"+TmpV);
        res[0] = TmpV*Math.cos(B)*Math.cos(L);
//        System.out.println("---------&&&&&&&&&&&&&&&&&&&&&&&&&&&=====Math.cos(B)===++++++++++"+ Math.cos(B));
//        System.out.println("---------&&&&&&&&&&&&&&&&&&&&&&&&&&&=====Math.cos(L)===++++++++++"+ Math.cos(L));
//        System.out.println("---------&&&&&&&&&&&&&&&&&&&&&&&&&&&=====Math.sin(B)===++++++++++"+ Math.sin(B));
//        System.out.println("---------&&&&&&&&&&&&&&&&&&&&&&&&&&&=====Math.sin(L)===++++++++++"+ Math.sin(L));
//        System.out.println("---------&&&&&&&&&&&&&&&&&&&&&&&&&&&========++++++++++"+ res[0]);
        res[1] = TmpV*Math.cos(B)*Math.sin(L);
//        System.out.println("---------BBBBBBBBBBBBBBB========++++++++++"+ res[1]);
        res[2] = (N*(1-e2)+hi)*Math.sin(B);
//        System.out.println("---------NNNNNNNNNNNNNNN========++++++++++"+ res[2]);
        return res;

    }

    public static void main(String[] args) {
        // MG2022000800$BDGGA,080449.00,3959.9754591,N,11647.3347721,E,4,29,1.1,28.3084,M,-7.8091,M,2.000,0000*77
        String  a = "28.3084";
        String b = "-7.8091";
        System.out.println(Double.parseDouble(a)+Double.parseDouble(b));
        BigDecimal a1 = new BigDecimal(a);
        BigDecimal b1 = new BigDecimal(b);
        System.out.println(a1.add(b1));
        a1 = a1.add(b1);
        System.out.println(a1);

        for( double i : GnssUtil.gen_xyz(4000.0024421,11647.3510191, 54.5148)){
            System.out.println(i);
        }
    }
}
