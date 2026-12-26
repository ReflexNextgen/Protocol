package io.netty.handler.codec;

import io.netty.channel.*;
import io.netty.buffer.ByteBuf;
import java.util.List;

public abstract class MessageToMessageDecoder<I> extends ChannelInboundHandlerAdapter {
    protected abstract void decode(ChannelHandlerContext ctx, I in, List<Object> out) throws Exception;
}
