package com.data.connector.communication.client.handle;

import com.data.connector.ConnectorGlobal;
import com.data.connector.communication.client.DeviceClient;
import com.data.connector.process.business.service.DeviceProcessService;
import com.data.connector.util.ConnectionUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liyudong
 * @version 1.0
 * @description 客户端处理器
 * @date 2023/10/13 16:58:47
 */
@Slf4j
public class ClientHandler extends ChannelInboundHandlerAdapter {
    /**
     * 定义一个消息分发处理类
     * 此类可以根据收到的信息，分配给不同的服务类处理,主要处理连接建立事件
     */

    private final DeviceClient deviceClient;
    private final DeviceProcessService deviceProcessService;
    public ClientHandler(DeviceClient deviceClient,DeviceProcessService deviceProcessService) {

        this.deviceProcessService = deviceProcessService;
        this.deviceClient = deviceClient;
    }

    /**
     * 通道注册事件
     *
     * @param ctx 通道上下文
     * @throws Exception
     */
    @Override
    public void channelRegistered(ChannelHandlerContext ctx) throws Exception {


        log.info("client:ip={}channelRegistered", ctx.channel().remoteAddress());

        super.channelRegistered(ctx);
    }

    /**
     * 卸载注册事件
     *
     * @param ctx 通道上下文
     * @throws Exception
     */
    @Override
    public void channelUnregistered(ChannelHandlerContext ctx) throws Exception {
        log.info("client:ip={}channelUnregistered", ctx.channel().remoteAddress());

        super.channelUnregistered(ctx);

    }

    /**
     * 通道激活事件，当连接到服务端成功时，此事件触发
     *
     * @param ctx 通道上下文
     * @throws Exception
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {

        String ipPort = ConnectionUtil.getIpPortFromChannel(ctx);
        String deviceCode =  ConnectorGlobal.ipToDeviceCodeMap.get(ipPort);
       if(deviceCode!=null){
           ConnectorGlobal.channelMap.put(deviceCode,ctx);
           ConnectorGlobal.sessionMapToDeviceCodeMap.put(ctx.channel().id().asLongText(),deviceCode);
       }
        log.info("client:ip={}channelActive", ctx.channel().remoteAddress());




    }

    /**
     * 通道断开事件，连接断开此事件卸载
     *
     * @param ctx 通道上下文
     * @throws Exception
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.info("client:ip={}channelInactive", ctx.channel().remoteAddress());
     ;ConnectorGlobal.sessionMapToDeviceCodeMap.remove(ctx.channel().id().asLongText());
    }

    /**
     * 有数据传入，需要读取
     *
     * @param ctx 通道上下文
     * @param msg
     * @throws Exception
     */
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

        ByteBuf byteBuf = (ByteBuf)msg;
        int size =  byteBuf.readableBytes();
        byte[] data = new byte[size];
        byteBuf.readBytes(data);
        byteBuf.release();

        deviceProcessService.handleData(ctx,data);




    }

    /**
     * 读取完毕事件，数据已经完全接收完毕
     *
     * @param ctx
     * @throws Exception
     */
    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) throws Exception {
    //    log.info("客户端:ip={}数据读取完毕", ctx.channel().remoteAddress());
        super.channelReadComplete(ctx);
    }

    /**
     * @param ctx 通道上下文
     * @param evt
     * @throws Exception
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        log.info("客户端:ip={}用户自定义事件触发", ctx.channel().remoteAddress());
        super.userEventTriggered(ctx, evt);
    }

    /**
     * 通道是否可写，或者通道缓冲区满
     *
     * @param ctx 通道上下文
     * @throws Exception
     */
    @Override
    public void channelWritabilityChanged(ChannelHandlerContext ctx) throws Exception {
        log.info("客户端:ip={}通道可写状态改变", ctx.channel().remoteAddress());
        super.channelWritabilityChanged(ctx);
    }

    /**
     * 通道异常事件出发
     *
     * @param ctx   通道上下文
     * @param cause
     * @throws Exception
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {

        log.info("客户端:ip={}通道发生异常", ctx.channel().remoteAddress());

        super.exceptionCaught(ctx, cause);
    }


}
