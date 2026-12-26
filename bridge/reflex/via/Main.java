package reflex.via;

import org.teavm.jso.JSExport;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.typedarrays.Int8Array;

public final class Main {
    @JSFunctor
    public interface Sink extends JSObject {
        void put(Int8Array packet);
    }

    @JSFunctor
    public interface Compress extends JSObject {
        void set(boolean inbound, int threshold);
    }

    @JSFunctor
    public interface Close extends JSObject {
        void close();
    }

    public static void main(String[] args) {
    }

    @JSExport
    public static void start() {
        Bridge.start();
        if (!Bridge.ready()) {
            throw new IllegalStateException("mappings not loaded");
        }
    }

    @JSExport
    public static Session open(int serverProtocol, Sink toGame, Sink toServer, Close close, Compress compress) {
        return new Session(serverProtocol, new Session.Out() {
            public void toGame(byte[] packet) {
                toGame.put(Int8Array.copyFromJavaArray(packet));
            }

            public void toServer(byte[] packet) {
                toServer.put(Int8Array.copyFromJavaArray(packet));
            }

            public void compress(boolean inbound, int threshold) {
                compress.set(inbound, threshold);
            }

            public void close() {
                close.close();
            }
        });
    }

    @JSExport
    public static void fromServer(Session session, Int8Array packet) throws Exception {
        session.fromServer(packet.copyToJavaArray());
    }

    @JSExport
    public static void fromGame(Session session, Int8Array packet) throws Exception {
        session.fromGame(packet.copyToJavaArray());
    }

    @JSExport
    public static void close(Session session) {
        session.close();
    }
}
