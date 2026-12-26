package io.netty.handler.codec;

import io.netty.channel.*;
import io.netty.buffer.ByteBuf;
import java.util.List;

public abstract class MessageToMessageEncoder<I> extends ChannelHandlerAdapter implements ChannelOutboundHandler {
    protected abstract void encode(ChannelHandlerContext ctx, I in, List<Object> out) throws Exception;
}
