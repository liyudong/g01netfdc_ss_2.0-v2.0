package com.data.connector.communication.server.handle;

import com.data.connector.ConnectorGlobal;
import com.data.connector.process.business.service.DeviceProcessService;
import com.data.connector.util.ConnectionUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liyudong
 * @version 1.0
 * @description 服务端处理
 * @date 2023/10/13 15:52:40
 */
@Slf4j
public class ServerHandler extends ChannelInboundHandlerAdapter {
	/**
	 * 定义一个消息分发处理类
	 * 此类可以根据收到的信息，分配给不同的服务类处理,主要处理连接建立事件
	 */

	private final DeviceProcessService deviceProcessService;

	public ServerHandler(DeviceProcessService deviceProcessService) {

		this.deviceProcessService = deviceProcessService;

	}

	@Override
	public void channelRegistered(ChannelHandlerContext ctx) throws Exception {

		log.info("server: ip={}channelRegistered", ctx.channel().remoteAddress());

	}

	@Override
	public void channelUnregistered(ChannelHandlerContext ctx) throws Exception {
		log.info("server: ip={}channelUnregistered", ctx.channel().remoteAddress());

	}

	@Override
	public void channelActive(ChannelHandlerContext ctx) throws Exception {
	log.info("server: ip={}channelActive", ctx.channel().remoteAddress());


	}

	@Override
	public void channelInactive(ChannelHandlerContext ctx) throws Exception {
		log.info("server: ip={}channelInactive", ctx.channel().remoteAddress());
		ConnectorGlobal.sessionMapToDeviceCodeMap.remove(ctx.channel().id().asLongText());
	}

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

		ByteBuf byteBuf = (ByteBuf) msg;
		int size = byteBuf.readableBytes();
		byte[] data = new byte[size];
		byteBuf.readBytes(data);
		//释放内存
		byteBuf.release();

		deviceProcessService.handleData(ctx, data);

	}

	@Override
	public void channelReadComplete(ChannelHandlerContext ctx) throws Exception {

		super.channelReadComplete(ctx);
	}

	@Override
	public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
		//log.info("服务端:ip={}userEventTriggered", ctx.channel().remoteAddress());
		super.userEventTriggered(ctx, evt);
	}

	@Override
	public void channelWritabilityChanged(ChannelHandlerContext ctx) throws Exception {

		super.channelWritabilityChanged(ctx);
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
		log.info("server:ip={} error ", ctx.channel().remoteAddress());

		super.exceptionCaught(ctx, cause);
	}

}
