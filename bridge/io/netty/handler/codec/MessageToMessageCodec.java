package io.netty.handler.codec;

import io.netty.channel.*;
import io.netty.buffer.ByteBuf;
import java.util.List;

public abstract class MessageToMessageCodec<I, O> extends ChannelDuplexHandler {
    protected abstract void encode(ChannelHandlerContext ctx, O in, List<Object> out) throws Exception;
    protected abstract void decode(ChannelHandlerContext ctx, I in, List<Object> out) throws Exception;
}
