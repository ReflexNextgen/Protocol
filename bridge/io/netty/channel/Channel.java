package io.netty.channel;

import io.netty.buffer.ByteBufAllocator;

public interface Channel {
    ChannelPipeline pipeline();
    EventLoop eventLoop();
    ByteBufAllocator alloc();
    boolean isOpen();
    boolean isActive();
    java.net.SocketAddress remoteAddress();
    ChannelFuture close();
    ChannelFuture closeFuture();
    ChannelFuture newFailedFuture(Throwable cause);
    ChannelFuture newSucceededFuture();
    ChannelFuture writeAndFlush(Object msg);
}
