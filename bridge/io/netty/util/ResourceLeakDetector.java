package io.netty.util;

public class ResourceLeakDetector<T> {
    public enum Level { DISABLED, SIMPLE, ADVANCED, PARANOID }
    public static void setLevel(Level level) {}
    public static Level getLevel() { return Level.DISABLED; }
}
