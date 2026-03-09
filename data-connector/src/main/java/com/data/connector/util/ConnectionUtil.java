package com.data.connector.util;

import com.data.common.utils.CRC16;
import io.netty.channel.ChannelHandlerContext;

import java.net.InetSocketAddress;

/**
 * @author liyudong
 * @version 1.0
 * @description IP工具类
 * @date 2023/11/1 10:19:17
 */
public class ConnectionUtil {
    public static String getIpPortFromChannel(ChannelHandlerContext ctx){
        InetSocketAddress remoteAddress = (InetSocketAddress) ctx.channel().remoteAddress();

        if(remoteAddress!=null){
            return  remoteAddress.getAddress().getHostAddress()+"_"+remoteAddress.getPort();
        }
        return "";

    }
    public static String getIp(ChannelHandlerContext ctx){
        InetSocketAddress remoteAddress = (InetSocketAddress) ctx.channel().remoteAddress();
        return remoteAddress.getAddress().getHostAddress();
    }
    public static boolean validateData(String data){
        int len = 14;
        if(data.length()!=len){
            return false;
        }
        String dataCrc16 = data.substring(data.length()-4);
        String validateCrc16 = CRC16.getCRC(data.substring(0,data.length()-4)).replaceAll("\\s","");
        return dataCrc16.contentEquals(validateCrc16);
    }

    public static void main(String[] args) {
        //090302326ECD09
        //13:22:26.233 [nioEventLoopGroup-3-1] ERROR c.d.c.c.c.h.ClientHandler - [channelRead,123] - 数据校验码错误:090302326ECD09
       System.out.println(validateData("090302326ECD09"));
    }
}
