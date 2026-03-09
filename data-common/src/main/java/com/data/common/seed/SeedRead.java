package com.data.common.seed;


import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ByteUtil;
import edu.iris.dmc.seedcodec.Steim2;
import edu.iris.dmc.seedcodec.SteimException;
import edu.sc.seis.seisFile.mseed.SeedFormatException;
import edu.sc.seis.seisFile.mseed.Utility;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * @Description
 * @Author liuhaochen
 * @Date 2023/10/26 026
 */
public class SeedRead {
    public static void main(String[] args) throws IOException {

        FileInputStream fis = new FileInputStream("C:\\Users\\root\\Desktop\\32.dat");
        DataInputStream dis = new DataInputStream(fis);
        byte[] all = dis.readAllBytes();
        fis.close();
        dis.close();
        // 波形标识符 char	2B	wc、wt或ws
        byte[] p1 = ArrayUtil.sub(all, 0, 2);
        // 包长索引+包序号 int	4B	数据包结构如图1
        byte[] p2 = ArrayUtil.sub(all, 2, 6);
        // 质量指示符 char	1B	常为D
        byte[] p3 = ArrayUtil.sub(all, 6, 7);
        // 保留字节 char	1B	空格
        byte[] p4 = ArrayUtil.sub(all, 7, 8);
        // 台站标识符	char 5B	格式为：xxxxx（台站代码）编码规则见地震行业的《地震数据通道编码》标准，如GZH。
        byte[] p5 = ArrayUtil.sub(all, 8, 13);
        // 位置标识符	char	2B	台站的地震计编号 00表示第一个地震计 01表示第二个地震计
        byte[] p6 = ArrayUtil.sub(all, 13, 15);
        // 通道标识符	char	3B	3个字符的通道代码，例如“BHZ”。当第三个字符为"."时，例如"BH."，则表明数据包采用512字节的miniseed包，三通道数据合并编码，通道顺序见第26项“通道顺序标识”。
        byte[] p7 = ArrayUtil.sub(all, 15, 18);
        // 台网编码	char	2B	台网代码，例如 GD表示广东
        byte[] p8 = ArrayUtil.sub(all, 18, 20);
        // 记录起始时间	byte	10B	绝对UTC时间
        byte[] p9 = ArrayUtil.sub(all, 20, 30);
        // 样本数目	short	2B	数据包采样点个数
        byte[] p10 = ArrayUtil.sub(all, 30, 32);
        // 采样率因子	short	2B	数据采样率因子：  >0表示 样本/s  <0表示 s/样本
        byte[] p11 = ArrayUtil.sub(all, 32, 34);
        // 采样率乘数	short	2B	>0表示乘因子    <0表示除因子
        byte[] p12 = ArrayUtil.sub(all, 34, 36);
        // 活动标志	byte	1B	见补充说明，bit7为入网标记
        byte[] p13 = ArrayUtil.sub(all, 36, 37);
        // 输入输出和时钟标志	byte	1B
        byte[] p14 = ArrayUtil.sub(all, 37, 38);
        // 数据质量标志	byte	1B	见miniSeed标准
        byte[] p15 = ArrayUtil.sub(all, 38, 39);
        // 后面子块数目	byte	1B	见miniSeed标准
        byte[] p16 = ArrayUtil.sub(all, 39, 40);
        // 时间校正值	int	4B
        byte[] p17 = ArrayUtil.sub(all, 40, 44);
        // 数据开始偏移量	short	2B	样本数据开始位置
        byte[] p18 = ArrayUtil.sub(all, 44, 46);
        // 第一个数据子块偏移	short	2B
        byte[] p19 = ArrayUtil.sub(all, 46, 48);
        // 子块类型	short	2B	1000子块或其他
        byte[] p20 = ArrayUtil.sub(all, 48, 50);
        // 下一子块字节号	short	2B	值恒为0：表示没有子块
        byte[] p21 = ArrayUtil.sub(all, 50, 52);
        // 编码格式	byte	1B	见miniSeed标准
        byte[] p22 = ArrayUtil.sub(all, 52, 53);
        // 字序	byte	1B	字节码顺序，高端或低端
        byte[] p23 = ArrayUtil.sub(all, 53, 54);
        // 数据记录长度	byte	1B	数据包的长度  8：表示256 byte 9：表示512 byte
        byte[] p24 = ArrayUtil.sub(all, 54, 55);
        // 保留字节	null	1B	Null保留
        byte[] p25 = ArrayUtil.sub(all, 55, 56);
        // 通道顺序标识	char	3B	数据区数据的通道顺序，例如：  ENZ 12Z  UVW
        byte[] p26 = ArrayUtil.sub(all, 56, 59);
        // 保留字节	null	1B	Null保留
        byte[] p27 = ArrayUtil.sub(all, 59, 60);
        // 量纲/灵敏度因子	int	4B	高2位：00无量纲 01位移 02速度 03加速度 低30位： 灵敏度因子
        byte[] p28 = ArrayUtil.sub(all, 60, 64);
        // 数据区	样本数据块	byte	192B  或448B	Steim压缩数据块
        byte[] p29 = ArrayUtil.sub(all, 64, 448);


        System.out.println("1波形标识符:" + new String(p1));
        System.out.println("2包长索引+包序号:" + ByteUtil.bytesToInt(p2));
        System.out.println("3质量指示符:" + new String(p3));
        System.out.println("4保留字节:" + new String(p4));
        System.out.println("5台站标识符:" + new String(p5));
        System.out.println("6位置标识符:" + new String(p6));
        System.out.println("7通道标识符:" + new String(p7));
        System.out.println("8台网编码:" + new String(p8));
        // todo 时间未完成，暂不解析
        System.out.println("9记录起始时间:" + new String(p9));
        System.out.println("10样本数目:" + Integer.parseInt(bytesToHexString(p10), 16));
        System.out.println("11采样率因子:" + Integer.parseInt(bytesToHexString(p11), 16));
        System.out.println("12采样率乘数:" + Integer.parseInt(bytesToHexString(p12), 16));
        System.out.println("13活动标志:" + ByteUtil.byteToUnsignedInt(p13[0]));
        System.out.println("14输入输出和时钟标志:" + ByteUtil.byteToUnsignedInt(p14[0]));
        System.out.println("15数据质量标志:" + ByteUtil.byteToUnsignedInt(p15[0]));
        System.out.println("16后面子块数目:" + ByteUtil.byteToUnsignedInt(p16[0]));
        System.out.println("17时间校正值:" + ByteUtil.bytesToInt(p17));
        System.out.println("18数据开始偏移量:" + Integer.parseInt(bytesToHexString(p18), 16));
        System.out.println("19第一个数据子块偏移:" + Integer.parseInt(bytesToHexString(p19), 16));
        System.out.println("20子块类型100:" + Integer.parseInt(bytesToHexString(p20), 16));
        System.out.println("21下一子块字节号:" + Integer.parseInt(bytesToHexString(p21), 16));
        System.out.println("22编码格式(11=Steim2):" + ByteUtil.byteToUnsignedInt(p22[0]));
        System.out.println("23字序:" + ByteUtil.byteToUnsignedInt(p23[0]));
        System.out.println("24数据记录长度:" + ByteUtil.byteToUnsignedInt(p24[0]));
        System.out.println("25保留字节:" + new String(p25));
        System.out.println("26通道顺序标识:" + new String(p26));
        System.out.println("27保留字节:" + new String(p27));
        System.out.println("28量纲/灵敏度因子:" + ByteUtil.bytesToInt(p28));
        System.out.println("29样本数据块:" + new String(p29));
        seisUtil(p29);

        // 涉及到IO流操作的时候一定要记得关闭文件，关闭最外层流即可关掉所有的流


    }

    /**
     * Byte数组转成16进制，用short类型转int
     *
     * @param bArr
     * @return
     */
    public static String bytesToHexString(byte[] bArr) {
        StringBuffer sb = new StringBuffer(bArr.length);
        for (int i = 0; i < bArr.length; i++) {
            String sTmp = Integer.toHexString(0xFF & bArr[i]);
            sb.append(sTmp);
        }
        return sb.toString();
    }

    public static void seisUtil(byte[] data) {
        try {


            Steim2 a = new Steim2();
            Steim2.main(null);
            int[] dec = Steim2.decode(data, 131,false);
            System.out.println(dec.length);
            for (int i : dec) {
                System.out.print(i +" ");
            }



        } catch (SteimException e) {
            throw new RuntimeException(e);
        }
    }

}
