package io.netty.buffer;

public interface ByteBufAllocator {
    ByteBufAllocator DEFAULT = new ByteBufAllocator() {};
    default ByteBuf buffer() { return new ByteBuf(256); }
    default ByteBuf buffer(int size) { return new ByteBuf(size); }
    default ByteBuf buffer(int size, int max) { return new ByteBuf(size); }
    default ByteBuf heapBuffer() { return new ByteBuf(256); }
    default ByteBuf heapBuffer(int size) { return new ByteBuf(size); }
    default ByteBuf heapBuffer(int size, int max) { return new ByteBuf(size); }
    default ByteBuf directBuffer() { return new ByteBuf(256); }
    default ByteBuf directBuffer(int size) { return new ByteBuf(size); }
}
