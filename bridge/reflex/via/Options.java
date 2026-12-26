package reflex.via;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.protocols.v26_3to26_4.provider.ConnectionOptionsProvider;

final class Options implements ConnectionOptionsProvider {
    @Override
    public void applyInbound(UserConnection connection, byte options, int threshold) {
        if ((options & COMPRESSION) != 0) {
            ((Session.User) connection).compress(true, threshold);
        }
    }

    @Override
    public void applyOutbound(UserConnection connection, byte options, int threshold) {
        if ((options & COMPRESSION) != 0) {
            ((Session.User) connection).compress(false, threshold);
        }
    }
}
