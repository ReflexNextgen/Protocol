package io.netty.channel;

public interface ChannelInboundHandler extends ChannelHandler {
    default void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {}
}
