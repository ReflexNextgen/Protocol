package io.netty.channel;

public interface ChannelHandler {
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @interface Sharable {}
    default void handlerAdded(ChannelHandlerContext ctx) throws Exception {}
    default void handlerRemoved(ChannelHandlerContext ctx) throws Exception {}
    default void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {}
}
