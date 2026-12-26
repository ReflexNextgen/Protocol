package io.netty.channel;

import io.netty.buffer.ByteBufAllocator;

public interface ChannelHandlerContext {
    Channel channel();
    ChannelPipeline pipeline();
    ByteBufAllocator alloc();
    ChannelHandlerContext fireChannelRead(Object msg);
    ChannelFuture write(Object msg);
    ChannelFuture write(Object msg, ChannelPromise promise);
    ChannelFuture writeAndFlush(Object msg);
}
