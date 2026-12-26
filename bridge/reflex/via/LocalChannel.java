package reflex.via;

import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoop;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.util.ArrayDeque;

final class LocalChannel implements Channel, EventLoop {
    private final Session.Out out;
    private final ArrayDeque<Runnable> later = new ArrayDeque<>();
    boolean open = true;

    LocalChannel(Session.Out out) {
        this.out = out;
    }

    void run() {
        Runnable next;
        while ((next = later.poll()) != null) {
            next.run();
        }
    }

    public void execute(Runnable task) {
        later.add(task);
    }

    public boolean inEventLoop() {
        return true;
    }

    public ChannelPipeline pipeline() {
        throw new UnsupportedOperationException("no pipeline");
    }

    public EventLoop eventLoop() {
        return this;
    }

    public ByteBufAllocator alloc() {
        return ByteBufAllocator.DEFAULT;
    }

    public boolean isOpen() {
        return open;
    }

    public boolean isActive() {
        return open;
    }

    public java.net.SocketAddress remoteAddress() {
        return null;
    }

    public ChannelFuture close() {
        if (open) {
            open = false;
            out.close();
        }
        return new Done(null);
    }

    public ChannelFuture closeFuture() {
        return new Done(null) {
            @Override
            public ChannelFuture addListener(GenericFutureListener<? extends Future<? super Void>> listener) {
                return this;
            }
        };
    }

    public ChannelFuture newFailedFuture(Throwable cause) {
        return new Done(cause);
    }

    public ChannelFuture newSucceededFuture() {
        return new Done(null);
    }

    public ChannelFuture writeAndFlush(Object msg) {
        throw new UnsupportedOperationException();
    }

    private class Done implements ChannelFuture {
        private final Throwable cause;

        Done(Throwable cause) {
            this.cause = cause;
        }

        public Channel channel() {
            return LocalChannel.this;
        }

        public boolean isSuccess() {
            return cause == null;
        }

        public Throwable cause() {
            return cause;
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        public ChannelFuture addListener(GenericFutureListener<? extends Future<? super Void>> listener) {
            try {
                ((GenericFutureListener) listener).operationComplete(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return this;
        }
    }
}
