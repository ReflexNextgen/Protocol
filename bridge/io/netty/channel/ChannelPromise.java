package io.netty.channel;

public interface ChannelPromise extends ChannelFuture {
    ChannelPromise setSuccess();
    boolean trySuccess();
}
