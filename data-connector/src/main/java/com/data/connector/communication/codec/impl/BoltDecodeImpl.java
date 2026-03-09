package com.data.connector.communication.codec.impl;


import com.data.common.utils.ByteUtil;
import com.data.connector.communication.codec.DecodeInf;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 螺栓解码类
 * @date 2023/10/23 08:14:21
 */
@Slf4j
public class BoltDecodeImpl extends ByteToMessageDecoder implements DecodeInf {
    /**
     * 消息头前两个字节,首字节为地址，第二个字节为功能码03
     */
    private static final int minLength = 3;
    /**
     * 消息长度为7
     */
    private static final int msgLength = 7;


    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf in, List<Object> out) throws Exception {


        int len = in.readableBytes();

        byte[] bakData = new byte[len];
        in.slice(0, len).readBytes(bakData);

        log.info("receive data{}", ByteUtil.toString(bakData));
        if (len >= minLength) {
            in.markReaderIndex();
            byte[] header = new byte[3];
            in.readBytes(header);

            byte firstByte =  header[0];
            int address = firstByte & 0xFF;
            int functionCode = 3;
            int dataLen = 2;
            log.info("address={},data-len={}", address, len);
            if (header[1]== functionCode &&header[2]==dataLen) {
                in.resetReaderIndex();

                int ableReadSize = in.readableBytes();
                log.info("able read size={}",ableReadSize);
                byte[] data = new byte[ableReadSize];
                in.readBytes(data);
                readWhole(out, data);

            }else if(header[1]==0x08){//注册包
                in.resetReaderIndex();
                if(len>=6){
                    byte[] data = new byte[6];
                    in.readBytes(data);
                    byte[] singlePackage = new byte[6];
                    System.arraycopy(data, 0, singlePackage, 0, 6);
                    ByteBuf frame = Unpooled.wrappedBuffer(singlePackage);
                    out.add(frame);
                }


            }else{
                //全部抛弃
                int innerLen = in.readableBytes();
                byte[] dirtyData = new byte[innerLen];
                in.readBytes(dirtyData);
                log.info("discard data{}",ByteUtil.toString(dirtyData));
            }

        }


    }

    /**
     * 读取一个完成的包
     * @param out
     * @param data
     */
    private void readWhole(List<Object> out, byte[] data) {
        log.info("whole data len={},data={}", data.length, ByteUtil.toString(data));
        if (data.length >= msgLength) {

            byte addressByte = data[0];
            int address = addressByte & 0xFF;
            byte functionCode = data[1];
            if (address > 0 && address < 255 && functionCode == 3) {
                byte[] singlePackage = new byte[msgLength];
                System.arraycopy(data, 0, singlePackage, 0, 7);
                ByteBuf frame = Unpooled.wrappedBuffer(singlePackage);
                out.add(frame);
                int remainSize = data.length - msgLength;
                if (remainSize > 0) {
                    byte[] remainData = new byte[remainSize];

                    System.arraycopy(data, msgLength, remainData, 0, remainSize);
                    readWhole(out, remainData);
                }


            }
        }
    }

}
