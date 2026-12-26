package io.netty.handler.codec;

import io.netty.channel.*;
import io.netty.buffer.ByteBuf;
import java.util.List;

public abstract class MessageToByteEncoder<I> extends ChannelHandlerAdapter implements ChannelOutboundHandler {
    protected abstract void encode(ChannelHandlerContext ctx, I in, ByteBuf out) throws Exception;
}
