package io.netty.channel;

import java.util.List;
import java.util.Map;

public interface ChannelPipeline {
    ChannelHandler get(String name);
    <T extends ChannelHandler> T get(Class<T> type);
    List<String> names();
    ChannelHandler first();
    Map<String, ChannelHandler> toMap();
    ChannelHandlerContext context(String name);
    ChannelHandlerContext context(ChannelHandler handler);
    ChannelPipeline addBefore(String base, String name, ChannelHandler handler);
    ChannelPipeline addAfter(String base, String name, ChannelHandler handler);
    ChannelPipeline addFirst(String name, ChannelHandler handler);
    ChannelPipeline addLast(String name, ChannelHandler handler);
    ChannelHandler remove(String name);
    ChannelPipeline remove(ChannelHandler handler);
    ChannelHandler replace(String old, String name, ChannelHandler handler);
}
