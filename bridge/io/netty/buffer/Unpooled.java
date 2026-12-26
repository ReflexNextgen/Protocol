package io.netty.buffer;

public final class Unpooled {
    public static final ByteBuf EMPTY_BUFFER = new ByteBuf(0);
    public static ByteBuf buffer() { return new ByteBuf(256); }
    public static ByteBuf buffer(int size) { return new ByteBuf(size); }
    public static ByteBuf wrappedBuffer(byte[] bytes) { return new ByteBuf(bytes); }
    public static ByteBuf copiedBuffer(byte[] bytes) { return new ByteBuf(bytes.clone()); }
}
