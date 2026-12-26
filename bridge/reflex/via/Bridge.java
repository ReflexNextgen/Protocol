package reflex.via;

import com.viaversion.viabackwards.api.ViaBackwardsPlatform;
import com.viaversion.viarewind.api.ViaRewindPlatform;
import com.viaversion.viaversion.ViaAPIBase;
import com.viaversion.viaversion.ViaManagerImpl;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.ViaAPI;
import com.viaversion.viaversion.api.configuration.ViaVersionConfig;
import com.viaversion.viaversion.api.connection.StorableObject;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.platform.ViaInjector;
import com.viaversion.viaversion.api.platform.ViaPlatform;
import com.viaversion.viaversion.api.platform.ViaPlatformLoader;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.protocol.version.VersionProvider;
import com.viaversion.viaversion.api.protocol.version.VersionType;
import com.viaversion.viaversion.commands.ViaCommandHandler;
import com.viaversion.viaversion.configuration.AbstractViaConfig;
import com.viaversion.viaversion.libs.fastutil.objects.ObjectLinkedOpenHashSet;
import com.viaversion.viaversion.libs.gson.JsonObject;
import com.viaversion.viaversion.protocol.ProtocolManagerImpl;
import com.viaversion.viaversion.protocols.v26_3to26_4.provider.ConnectionOptionsProvider;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.logging.Logger;

public final class Bridge {
    private static final Logger LOG = Logger.getLogger("Via");
    private static final File FOLDER = new File("via");
    private static boolean started;

    public static void start() {
        if (started) {
            return;
        }
        started = true;
        Via.init(ViaManagerImpl.builder().platform(new Platform()).injector(new Injector()).loader(new Loader())
                .commandHandler(new ViaCommandHandler(false)).build());
        ViaManagerImpl manager = (ViaManagerImpl) Via.getManager();
        Platform.CONFIG.reload();
        manager.addEnableListener(() -> {
            new Backwards().start();
            new Rewind().start();
        });
        manager.init();
        manager.onServerLoaded();
        ProtocolManagerImpl protocols = (ProtocolManagerImpl) manager.getProtocolManager();
        protocols.setMaxProtocolPathSize(Integer.MAX_VALUE);
        protocols.setMaxPathDeltaIncrease(-1);
        protocols.refreshVersions();
    }

    public static boolean ready() {
        ProtocolManagerImpl protocols = (ProtocolManagerImpl) Via.getManager().getProtocolManager();
        if (!protocols.hasLoadedMappings() && !protocols.checkForMappingCompletion(true)) {
            return false;
        }
        Via.getManager().getProviders().use(ConnectionOptionsProvider.class, new Options());
        return true;
    }

    static final class Target implements StorableObject {
        final ProtocolVersion version;

        Target(int protocol) {
            version = ProtocolVersion.getProtocol(VersionType.RELEASE, protocol);
        }
    }

    private static final class Platform implements ViaPlatform<UserConnection> {
        static final AbstractViaConfig CONFIG = new AbstractViaConfig(new File(FOLDER, "viaversion.yml"), LOG) {
            @Override
            public Map<String, Object> loadConfig(File file) {
                Map<String, Object> values = new HashMap<>();
                values.put("check-for-updates", false);
                values.put("simulate-pt", true);
                values.put("packet-limiter", off());
                values.put("packet-size-limiter", off());
                values.put("logging", new HashMap<String, Object>());
                return values;
            }

            private Map<String, Object> off() {
                Map<String, Object> values = new HashMap<>();
                values.put("enabled", false);
                return values;
            }

            @Override
            public void save(File file, Map<String, Object> values) {
            }

            @Override
            public List<String> getUnsupportedOptions() {
                return List.of();
            }

            @Override
            public boolean isCheckForUpdates() {
                return false;
            }
        };

        private final ViaAPI<UserConnection> api = new ViaAPIBase<UserConnection>() {
            @Override
            public ProtocolVersion getPlayerProtocolVersion(UserConnection player) {
                return player.getProtocolInfo().protocolVersion();
            }

            @Override
            public void sendRawPacket(UserConnection player, ByteBuf packet) {
                player.scheduleSendRawPacket(packet);
            }
        };

        public Logger getLogger() {
            return LOG;
        }

        public String getPlatformName() {
            return "Reflex";
        }

        public String getPlatformVersion() {
            return "1";
        }

        public boolean isProxy() {
            return true;
        }

        public ViaAPI<UserConnection> getApi() {
            return api;
        }

        public ViaVersionConfig getConf() {
            return CONFIG;
        }

        public File getDataFolder() {
            return FOLDER;
        }
    }

    private static final class Injector implements ViaInjector {
        public void inject() {
        }

        public void uninject() {
        }

        public ProtocolVersion getServerProtocolVersion() {
            return ProtocolVersion.v1_8;
        }

        public SortedSet<ProtocolVersion> getServerProtocolVersions() {
            SortedSet<ProtocolVersion> versions = new ObjectLinkedOpenHashSet<>();
            versions.addAll(ProtocolVersion.getProtocols());
            return versions;
        }

        public String getEncoderName() {
            return "via-encoder";
        }

        public String getDecoderName() {
            return "via-decoder";
        }

        public JsonObject getDump() {
            return new JsonObject();
        }
    }

    private static final class Loader implements ViaPlatformLoader {
        public void load() {
            Via.getManager().getProviders().use(VersionProvider.class, user -> user.get(Target.class).version);
        }

        public void unload() {
        }
    }

    private static final class Backwards implements ViaBackwardsPlatform {
        void start() {
            com.viaversion.viabackwards.ViaBackwardsConfig config = new com.viaversion.viabackwards.ViaBackwardsConfig(new File(FOLDER, "viabackwards.yml"), LOG) {
                @Override
                public Map<String, Object> loadConfig(File file) {
                    Map<String, Object> values = new HashMap<>();
                    values.put("dialog-style", new HashMap<String, Object>());
                    values.put("fix-1_13-face-player", true);
                    return values;
                }

                @Override
                public void save(File file, Map<String, Object> values) {
                }
            };
            config.reload();
            init(config);
            enable();
        }

        public Logger getLogger() {
            return LOG;
        }

        public boolean isOutdated() {
            return false;
        }

        public void disable() {
        }

        public File getDataFolder() {
            return FOLDER;
        }
    }

    private static final class Rewind implements ViaRewindPlatform {
        void start() {
            com.viaversion.viarewind.ViaRewindConfig config = new com.viaversion.viarewind.ViaRewindConfig(new File(FOLDER, "viarewind.yml"), LOG) {
                @Override
                public Map<String, Object> loadConfig(File file) {
                    Map<String, Object> values = new HashMap<>();
                    values.put("cooldown-indicator", "TITLE");
                    values.put("max-book-pages", 100);
                    values.put("max-book-page-length", 5000);
                    values.put("always-show-original-mob-name", true);
                    values.put("world-border-particle", "fireworksSpark");
                    values.put("enable-offhand", true);
                    values.put("offhand-command", "/offhand");
                    values.put("emulate-levitation-effect", true);
                    values.put("handle-player-combat-packet", true);
                    return values;
                }

                @Override
                public void save(File file, Map<String, Object> values) {
                }
            };
            config.reload();
            init(config);
        }

        public Logger getLogger() {
            return LOG;
        }

        public File getDataFolder() {
            return FOLDER;
        }
    }
}
