package com.data.connector.communication.client;

import com.data.connector.communication.client.handle.ClientHandler;
import com.data.connector.communication.codec.impl.BoltDecodeImpl;
import com.data.connector.process.business.service.DeviceProcessService;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备TCP客户端
 * @date 2023/10/13 16:57:17
 */
@Slf4j
@Data
public class DeviceClient {
    private String ip;
    private int port;

    private DeviceProcessService deviceProcessService;

    ChannelFuture f = null;
    EventLoopGroup workerGroup = null;

    public DeviceClient(String ip, int port, DeviceProcessService deviceProcessService) {
        this.ip = ip;
        this.port = port;

        this.deviceProcessService = deviceProcessService;

    }



    //开启服务端
    public void start(DeviceClient client) {
        log.info("开始连接远端设备IP={}，PORT={}", ip, port);
        workerGroup = new NioEventLoopGroup();

        try {
            Bootstrap b = new Bootstrap();
            b.group(workerGroup);
            b.channel(NioSocketChannel.class);
            b.option(ChannelOption.SO_KEEPALIVE, true);
            b.option(ChannelOption.RCVBUF_ALLOCATOR, new FixedRecvByteBufAllocator(5000));

            b.handler(new ChannelInitializer<SocketChannel>() {

                @Override
                public void initChannel(SocketChannel ch)
                        throws Exception {
                    ch.pipeline().addLast(new BoltDecodeImpl());
                    ch.pipeline().addLast(
                            new ClientHandler(client, deviceProcessService));

                }
            });

            f = b.connect(ip, port).sync();

            f.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            log.info("客户端连接出现异常{}", e.getMessage());
            e.printStackTrace();

        }catch (Exception e){
            log.info("客户端连接出现异常{}", e.getMessage());
            e.printStackTrace();
        }
        finally {

            workerGroup.shutdownGracefully();
        }
    }

    /**
     * 重连方法
     */
    public void reconnect() {
          try{

              workerGroup.shutdownGracefully();

              this.start(this);
          }catch (Exception e){
              e.printStackTrace();
          }



    }

    /**
     * 关闭
     */
    public void close(){
        try{

            workerGroup.shutdownGracefully();


        }catch (Exception e){
            e.printStackTrace();
        }
    }


}
