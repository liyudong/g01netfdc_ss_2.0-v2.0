package com.data.web.controller.longyangxia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
/**
 * @author Liu Haochen
 * @date 2021/11/26 16:18
 */


/**
 * 注意用到的输入输出流DataInputStream和DataOutputStream，成对出现，最好用字节流
 */
// 客户端类
public class ChatTCPClient {//创建公共类
    private static final Logger log = LoggerFactory.getLogger(ChatTCPClient.class);
    private String host = "127.0.0.1";// 默认连接到本机
    private int port = 30000;// 默认连接到端口8189

    private ChatTCPClient() {

    }

    // 连接到指定的主机和端口
    public ChatTCPClient(String host, int port) {//构造方法
        this.host = host;//将构造方法的参数host传递给类变量host
        this.port = port;//将构造方法的参数port传递给类变量port
    }

    public String getChat(String send) {//chat方法
        String accpet = "";
        try {
            // 连接到服务器
            Socket socket = new Socket(host, port);//创建Socket类对象

            if (!socket.isConnected()) {
                log.warn("请注意，Socket 连接失败！");
                socket.close();//关闭Socket监听
                return accpet;
            }
            try {
                // 读取服务器端传过来信息的DataInputStream
                DataInputStream in = new DataInputStream(socket
                        .getInputStream());
                // 向服务器端发送信息的DataOutputStream
                DataOutputStream out = new DataOutputStream(socket
                        .getOutputStream());
                log.info("客户端向TCP服务发送：" + send);
                out.writeBytes(send);//将客户端的信息传递给服务器
                accpet = in.readUTF();// 读取来自服务器的信息
                log.info("来自TCP 服务器的消息：" + send);
                // System.out.println(accpet);//输出来自服务器的信息


            } finally {
                socket.close();//关闭Socket监听
            }
        } catch (IOException e) {//捕获异常
            log.error("tcp客户端连接或获取信息异常！", e);
        }
        return accpet;
    }

    public static void main(String[] args) {//主程序方法
        // new ChatTCPClient("192.168.3.146",30000).getChat("Q1\r");//调用chat方法
        new ChatTCPClient().getChat("Q1\r");//调用chat方法
    }
}
