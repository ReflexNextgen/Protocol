package io.netty.handler.codec;

import io.netty.channel.*;
import io.netty.buffer.ByteBuf;
import java.util.List;

public abstract class ByteToMessageDecoder extends ChannelInboundHandlerAdapter {
    protected abstract void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception;
}
