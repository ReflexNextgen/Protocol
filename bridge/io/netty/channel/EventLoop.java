package io.netty.channel;

public interface EventLoop extends java.util.concurrent.Executor {
    boolean inEventLoop();
}
