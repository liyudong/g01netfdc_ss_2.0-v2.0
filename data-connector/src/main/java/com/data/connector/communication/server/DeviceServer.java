package com.data.connector.communication.server;

import com.data.connector.communication.codec.impl.BoltDecodeImpl;
import com.data.connector.communication.server.handle.ServerHandler;
import com.data.connector.process.business.service.DeviceProcessService;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liyudong
 * @version 1.0
 * @description 数据接收服务
 * @date 2023/10/13 15:47:38
 */
@Slf4j
public class DeviceServer {
    private int port;
    private final DeviceProcessService deviceProcessService;
    EventLoopGroup workerGroup;
    EventLoopGroup bossGroup;
    // constructor
    public DeviceServer(int port, DeviceProcessService deviceProcessService) {
       this.port = port;
        this.deviceProcessService = deviceProcessService;

   }


    public synchronized void run() throws Exception {
        bossGroup = new NioEventLoopGroup();
        workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch)
                                throws Exception {
                            //添加螺栓解码器
                           ch.pipeline().addLast(new BoltDecodeImpl());
                            ch.pipeline().addLast(
                                    new ServerHandler(deviceProcessService));

                        }
                    }).option(ChannelOption.SO_BACKLOG, 128).childOption(ChannelOption.RCVBUF_ALLOCATOR, new FixedRecvByteBufAllocator(5000))
                    .childOption(ChannelOption.SO_KEEPALIVE, true);
            log.info("启动本地服务端：port=={}",port);
            ChannelFuture f = b.bind(port).sync();
            f.channel().closeFuture().sync();
        } finally {
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }
  public void close(){
      workerGroup.shutdownGracefully();
      bossGroup.shutdownGracefully();
  }


}
