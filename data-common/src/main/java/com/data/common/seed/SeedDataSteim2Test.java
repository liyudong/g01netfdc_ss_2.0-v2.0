package com.data.common.seed;

import cn.hutool.core.text.StrSplitter;
import cn.hutool.core.util.ByteUtil;
import edu.iris.dmc.seedcodec.Steim2;
import edu.iris.dmc.seedcodec.SteimException;
import edu.iris.dmc.seedcodec.SteimFrameBlock;

import java.math.BigInteger;

/**
 * @Description
 * @Author liuhaochen
 * @Date 2023/10/26 026
 */
public class SeedDataSteim2Test extends SteimFrameBlock {
    public SeedDataSteim2Test(int numFrames, int steimVersion) {
        super(numFrames, steimVersion);
    }

    public static void main(String[] args) throws Exception {
        // int[] enc = new int[131];
        // SteimFrameBlock sfb = Steim2.encode(enc, 7);
        // int[] dec = Steim2.decode(sfb.getEncodedData(), 131, false);
        int[] data = getData();

        // 压缩帧率= 数据个数/16
        SteimFrameBlock sfb = Steim2.encode(data, data.length / 16);
        byte[] enc = sfb.getEncodedData();
        System.out.println("NumFrames帧数" + sfb.getNumFrames());
        System.out.println("SteimVersion版本" + sfb.getSteimVersion());
        System.out.println("NumSamples样品数" + sfb.getNumSamples());

        // System.out.println("压缩帧"+ sfb.getSteimFrames());

        System.out.println("byte长度：" + enc.length);
        System.out.println("压缩算3法后：");
        for (int i = 0; i < enc.length; i++) {
            byte b = enc[i];
            System.out.print(b + " ");
        }
        System.out.println();
        System.out.println("-------------------------------------------");
        int[] dec = Steim2.decode(enc, sfb.getNumSamples(), false);
        System.out.println(String.format("解压后数据:(样本数目长度:%s)",dec.length));
        for (int i = 0; i < dec.length; i++) {
            int x = dec[i];
            System.out.print(x + " ");
        }
        System.out.println();
        System.out.println("-------------------------------------------");

        getData2();
    }


    public static byte[] getData2() throws SteimException {
        System.out.println("=============================================");
        String data1 = "02 AA AA AA BF FD 04 E5 CF FD E0 65 40 04 3F 55 5F FB C1 77 60 04 3E 89 7F FB C1 7A 60 04 3E 86 5F FB C0 EF 60 04 3F 11 5F FF EF C2 7F FF 6E 3B 7F FE 82 75 7F FE 82 4A 5F FF 6E 10 7F FF EF E7 ".replaceAll(" ", "");
        String data = "02 AA AA AA FF F4 2C 5C FF EF 0F CE 40 10 F4 06 7F FF BF 29 7F FD BA 24 7F FA 0D DA 7F FA 0E 69 7F FD BA 73 7F FF BE 42 BF 2E 7F B4 40 00 00 47 40 00 00 FD 40 00 02 52 40 00 03 45 40 00 03 4C ".replaceAll(" ", "");
        String[] str = StrSplitter.splitByLength(data, 2);
        byte[] enc = new byte[str.length];
        for (int i = 0; i < str.length; i++) {
            // enc[i]= (byte)new BigInteger(str[i],16).shortValue();
            enc[i] = ByteUtil.intToByte(Integer.parseInt(str[i], 16));
        }
        int[] dec = Steim2.decode(enc, 14, false);

        System.out.println(String.format("解压后数据:(样本数目长度:%s)",dec.length));
        for (int i = 0; i < dec.length; i++) {
            int x = dec[i];
            System.out.print(x + " ");
        }
        System.out.println();
        return enc;
    }

    public static int[] getData() {
        String data = "FF EB 84 78 FF E5 AA 3F FF F0 BB 09 FF E4 21 86 FF E1 B6 80 FF DD AB 4A FF E8 2D 22 FF E8 A7 32 FF E6 B7 8F FF EB 81 84 FF E5 A9 F1 FF F0 B7 B3 FF E4 24 95 FF E1 B5 6A FF DD AB 8B FF E8 2C BE FF E8 A9 5A FF E6 B5 69 FF EB 80 DB FF E5 AD DD FF F0 B3 20 FF E4 29 A2 FF E1 B0 A2 FF DD AC 61 FF E8 2E DE FF E8 A9 EC FF E6 B4 C9 FF EB 82 31 FF E5 B5 DE FF F0 B1 2A FF E4 2B E0 FF E1 AC 0D FF DD AC 9F FF E8 32 DD FF E8 A7 B7 FF E6 B5 85 FF EB 81 15 FF E5 BA D6 FF F0 B0 54 FF E4 2A 0B FF E1 A9 D1 FF DD AA D6 FF E8 32 A1 FF E8 A5 ED FF E6 B6 D4 FF EB 7E 27 FF E5 B8 30 FF F0 AD BC FF E4 28 4F FF E1 A9 69 FF DD AA 04 FF E8 2D D8 FF E8 A6 65 FF E6 B7 DF FF EB 7D 71 FF E5 B4 3D FF F0 AA BB FF E4 26 9F FF E1 AC 42 FF DD AB 7A FF E8 2A FE FF E8 A8 A8 FF E6 B7 5B FF EB 7F 70 FF E5 B4 BA FF F0 AC 11 FF E4 25 8A FF E1 AF 64 FF DD AC FC FF E8 2B 88 FF E8 AB 60 FF E6 B6 31 FF EB 82 1A FF E5 B8 ED FF F0 B0 1E FF E4 24 8C FF E1 AF 1B FF DD AD 04 FF E8 2B 39 FF E8 AB 15 FF E6 B6 27 FF EB 83 27 FF E5 BB 9D FF F0 B2 CA FF E4 20 7C FF E1 AD 3D FF DD AA 04 FF E8 28 69 FF E8 A9 04 FF E6 B7 26 FF EB 83 B1 FF E5 B9 45 FF F0 B3 6B FF E4 1C 04 FF E1 AC 66 FF DD A5 F5 FF E8 28 7E FF E8 A8 4F FF E6 B9 34 FF EB 83 7A FF E5 B4 65 FF F0 B2 F6 FF E4 1B 2E FF E1 AC 60 FF DD A6 18 FF E8 2A C3 FF E8 A7 F0 FF E6 BC 16 FF EB 81 B4 FF E5 AF 0B FF F0 B3 63 FF E4 1D 73 FF E1 AB 6D FF DD A8 78 FF E8 2A 22 FF E8 A8 14 FF E6 BF A5 FF EB 80 1B FF E5 AC 30 FF F0 B3 35 FF E4 1F E4 FF E1 A9 11 FF DD A8 80 FF E8 27 DE FF E8 AA 12 FF E6 C2 D6 FF EB 7D 42 FF E5 AE A8 FF F0 B0 87 FF E4 1E F7 FF E1 A7 F0 FF DD A8 58 FF E8 27 69 FF E8 AD 5D FF E6 C3 68 FF EB 79 93 FF E5 B1 51 FF F0 B0 43 FF E4 1A F0 FF E1 A9 2C FF DD AA 4B FF E8 2A 3C FF E8 B0 0B FF E6 C1 A9 FF EB 78 B0 FF E5 B0 C9 FF F0 B3 6E FF E4 17 8F FF E1 A7 FF FF DD AE 0C FF E8 2D 01 FF E8 AF 7B FF E6 BD 52 FF EB 78 90 FF E5 B0 F2 FF F0 B5 C4 FF E4 14 35 FF E1 A2 19 FF DD B1 BC FF E8 2D 2E FF E8 AC A3 FF E6 B7 48 FF EB 78 16 FF E5 B0 9F FF F0 B5 22 FF E4 0E CE FF E1 9D B2 FF DD B4 AC FF E8 2D 61 FF E8 A9 25 FF E6 B5 3B FF EB 7A 58 FF E5 AE 6E FF F0 B2 35 FF E4 0D 14 FF E1 9C F7 FF DD B6 69 FF E8 2F 48 FF E8 A8 34 FF E6 B7 30 FF EB 7C ED FF E5 AD 0B FF F0 B1 7A FF E4 12 5D FF E1 9C 79 FF DD B3 78 FF E8 30 61 FF E8 AC 6A FF E6 B8 F0 FF EB 7A 40 FF E5 AD 59 FF F0 B4 23 FF E4 19 23 FF E1 9B DA FF DD AE 88 FF E8 2D DB FF E8 B0 33 FF E6 BA 2C FF EB 74 BB FF E5 AD D9 FF F0 B7 1C FF E4 1C 19 FF E1 9C 32 FF DD AD 76 FF E8 2B 87 FF E8 B0 71 FF E6 BB E7 FF EB 72 D5 FF E5 AC 66 FF F0 BA 2F FF E4 1C 02 FF E1 9D 4D FF DD AE 80 FF E8 2B B8 FF E8 AD 82 FF E6 BE E4 FF EB 74 A9 FF E5 A9 CA FF F0 BD 02 FF E4 1D CF FF E1 9F 31 FF DD AE 2E FF E8 2B B1 FF E8 A8 F2 FF E6 C1 5E FF EB 76 47 FF E5 AA 68 FF F0 BC C9 FF E4 21 00 FF E1 A1 DB FF DD AA 8B FF E8 2C C9 FF E8 A6 81 FF E6 C1 0D FF EB 77 75 FF E5 AE 0B FF F0 BA 09 FF E4 21 3C FF E1 A4 FD FF DD A7 64 FF E8 2E 74 FF E8 A5 A6 FF E6 BF DF FF EB 79 D0 FF E5 AF 1B FF F0 B7 49 FF E4 20 04 FF E1 A7 41 FF DD A8 9D FF E8 2C 9A FF E8 A4 68 FF E6 BE A6 FF EB 7D A2 FF E5 AC 20 FF F0 B4 8A FF E4 20 64 FF E1 A6 19 FF DD AA 6E FF E8 29 BC FF E8 A4 7C FF E6 BD C7 FF EB 81 CE FF E5 AA D8 FF F0 B3 61 FF E4 21 43 FF E1 A1 C4 FF DD AC CD FF E8 29 BF FF E8 A6 00 FF E6 BE D3 FF EB 82 ED FF E5 AD B8 FF F0 B5 55 FF E4 23 4D FF E1 9E EB FF DD AE DB FF E8 2C 02 FF E8 A4 1E FF E6 C2 30 FF EB 82 9F FF E5 AE E0 FF F0 B7 8A FF E4 25 E7 FF E1 A1 7E FF DD AC 7D FF E8 31 AF FF E8 9E CC FF E6 C3 F9 FF EB 80 64 FF E5 AF 6B FF F0 B8 25 FF E4 28 58 FF E1 A6 93 FF DD A8 CF FF E8 37 0B FF E8 9A C2 FF E6 C0 87 FF EB 7B 5A FF E5 B2 6E FF F0 B7 B7 FF E4 2A 79 FF E1 A8 3E FF DD A8 A8 FF E8 35 8C FF E8 99 FE FF E6 BD B5 FF EB 77 FE FF E5 B3 2C FF F0 B5 00 FF E4 27 F5 FF E1 A6 11 FF DD A7 FA FF E8 31 9C FF E8 9E 61 FF E6 BF 9C FF EB 76 7F FF E5 B0 6F FF F0 B1 82 FF E4 22 BD FF E1 A2 28 FF DD A6 F5 FF E8 31 93 FF E8 A4 02 FF E6 C2 0E FF EB 75 8F FF E5 AE 82 FF F0 B0 A5 FF E4 21 E5 FF E1 9F 41 FF DD A9 25 FF E8 33 19 FF E8 A7 A6 FF E6 C2 A1 FF EB 76 E0 FF E5 AF FD FF F0 AF F5 FF E4 24 E9 FF E1 9C 18 FF DD AB 47 FF E8 33 F1 FF E8 AB C4 FF E6 C4 F8 FF EB 7A 07 FF E5 B4 85 FF F0 AE 22 FF E4 26 94 FF E1 99 41 FF DD AD 19 FF E8 33 DC FF E8 B0 0E FF E6 C9 6C FF EB 7C E5 FF E5 BA 47 FF F0 AE A3 FF E4 25 88 FF E1 9A 8C FF DD AF 08 FF E8 2F FD FF E8 B1 14 FF E6 CA A6 FF EB 7F EC FF E5 BD 0B FF F0 AF CE FF E4 25 47 FF E1 9D 8F FF DD AE 69 FF E8 29 A6 FF E8 AE 8C FF E6 CA C7 FF EB 85 37 FF E5 BA CC FF F0 AD B9 FF E4 26 BA FF E1 9F FA FF DD AA 30 FF E8 25 E5 FF E8 AB 46 FF E6 CC 4E FF EB 8A F0 FF E5 B7 3D FF F0 AB F1 FF E4 25 1F FF E1 A3 04 FF DD A8 52 FF E8 26 2F FF E8 AA F4 FF E6 CD 1B FF EB 8C 78 FF E5 B3 42 FF F0 AF CF FF E4 21 18 FF E1 A3 5D FF DD AC 76 FF E8 25 55 FF E8 AE F9 FF E6 CD E5 FF EB 8A 9E FF E5 B0 D3 FF F0 B4 8C FF E4 1F 4E FF E1 9F 83 FF DD B1 EB FF E8 1E BB FF E8 B1 6A FF E6 CB AF FF EB 88 BB FF E5 B2 CB FF F0 B2 CF FF E4 1D 7B FF E1 9C 53 FF DD B4 2C FF E8 19 55 FF E8 B2 2F FF E6 C6 C2 FF EB 87 46 FF E5 B5 D1 FF F0 AE 32 FF E4 19 64 FF E1 9A F0 FF DD B2 BC FF E8 1B 03 FF E8 B5 F5 FF E6 C3 DF FF EB 86 5F FF E5 B6 D3 FF F0 AD D3 FF E4 16 BB FF E1 98 29 FF DD B0 32 FF E8 1E D7 FF E8 B7 DC FF E6 C1 95 FF EB 89 01 FF E5 B5 CF FF F0 AF D2 FF E4 17 49 FF E1 95 08 FF DD AD 87 FF E8 22 C0 FF E8 B6 4C FF E6 BF 40 FF EB 8B 04 FF E5 B3 A6 FF F0 B0 B0 FF E4 17 A2 FF E1 93 F6 FF DD A9 5D FF E8 28 81 FF E8 B4 12 FF E6 BF 78".replaceAll(" ", "");
        // String[] str = StrUtil.splitToArray(data, " ");
        String[] str = StrSplitter.splitByLength(data, 8);

        int[] int10 = new int[str.length];
        System.out.println("原始数据:长度" + int10.length);

        for (int i = 0; i < str.length; i++) {
            // int10[i] = Integer.parseInt(s, 16);
            String s = str[i];
            int10[i] = new BigInteger(s, 16).shortValue();
            System.out.print(int10[i] + " ");
        }
        System.out.println("\n数据int长度：" + int10.length);
        System.out.println("-------------------------------------------");
        return int10;

    }
}
