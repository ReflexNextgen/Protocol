package reflex.via;

import com.viaversion.viaversion.connection.UserConnectionImpl;
import com.viaversion.viaversion.exception.CancelCodecException;
import com.viaversion.viaversion.exception.CancelDecoderException;
import com.viaversion.viaversion.exception.CancelEncoderException;
import com.viaversion.viaversion.protocol.ProtocolPipelineImpl;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;

public final class Session {
    public interface Out {
        void toGame(byte[] packet);

        void toServer(byte[] packet);

        void compress(boolean inbound, int threshold);

        void close();
    }

    private final Out out;
    private final LocalChannel channel;
    private final User user;

    public Session(int serverProtocol, Out out) {
        this.out = out;
        channel = new LocalChannel(out);
        user = new User();
        new ProtocolPipelineImpl(user);
        user.put(new Bridge.Target(serverProtocol));
    }

    public synchronized void fromServer(byte[] packet) throws Exception {
        if (!user.checkClientboundPacket()) {
            return;
        }
        ByteBuf buf = Unpooled.buffer(packet.length).writeBytes(packet);
        try {
            if (user.shouldTransformPacket()) {
                user.transformClientbound(buf, CancelDecoderException::generate);
            }
        } catch (Exception e) {
            if (cancelled(e)) {
                channel.run();
                return;
            }
            throw e;
        }
        out.toGame(bytes(buf));
        channel.run();
    }

    public synchronized void fromGame(byte[] packet) throws Exception {
        if (!user.checkServerboundPacket(packet.length)) {
            return;
        }
        ByteBuf buf = Unpooled.buffer(packet.length).writeBytes(packet);
        try {
            if (user.shouldTransformPacket()) {
                user.transformServerbound(buf, CancelEncoderException::generate);
            }
        } catch (Exception e) {
            if (cancelled(e)) {
                channel.run();
                return;
            }
            throw e;
        }
        out.toServer(bytes(buf));
        channel.run();
    }

    public synchronized void close() {
        channel.open = false;
        user.setActive(false);
        com.viaversion.viaversion.api.Via.getManager().getConnectionManager().onDisconnect(user);
    }

    private static boolean cancelled(Throwable e) {
        for (; e != null; e = e.getCause()) {
            if (e instanceof CancelCodecException) {
                return true;
            }
        }
        return false;
    }

    private static byte[] bytes(ByteBuf buf) {
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        return bytes;
    }

    final class User extends UserConnectionImpl {
        User() {
            super(channel, true);
        }

        void compress(boolean inbound, int threshold) {
            out.compress(inbound, threshold);
        }

        @Override
        public void sendRawPacket(ByteBuf packet) {
            out.toGame(bytes(packet));
        }

        @Override
        public void scheduleSendRawPacket(ByteBuf packet) {
            channel.execute(() -> out.toGame(bytes(packet)));
        }

        @Override
        public ChannelFuture sendRawPacketFuture(ByteBuf packet) {
            out.toGame(bytes(packet));
            return channel.newSucceededFuture();
        }

        @Override
        public void sendRawPacketToServer(ByteBuf packet) {
            out.toServer(bytes(packet));
        }

        @Override
        public void scheduleSendRawPacketToServer(ByteBuf packet) {
            channel.execute(() -> out.toServer(bytes(packet)));
        }
    }
}
