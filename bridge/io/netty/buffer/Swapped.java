package io.netty.buffer;

import java.nio.ByteOrder;

final class Swapped extends ByteBuf {
    private final ByteBuf buf;

    Swapped(ByteBuf buf) {
        super(0);
        this.buf = buf;
    }

    @Override public ByteBuf order(ByteOrder order) { return order == ByteOrder.LITTLE_ENDIAN ? this : buf; }
    @Override public ByteBuf ensureWritable(int n) { buf.ensureWritable(n); return this; }
    @Override public int capacity() { return buf.capacity(); }
    @Override public byte[] array() { return buf.array(); }
    @Override public int arrayOffset() { return buf.arrayOffset(); }
    @Override public int readerIndex() { return buf.readerIndex(); }
    @Override public int writerIndex() { return buf.writerIndex(); }
    @Override public ByteBuf readerIndex(int index) { buf.readerIndex(index); return this; }
    @Override public ByteBuf writerIndex(int index) { buf.writerIndex(index); return this; }
    @Override public int readableBytes() { return buf.readableBytes(); }
    @Override public int writableBytes() { return buf.writableBytes(); }
    @Override public boolean isReadable() { return buf.isReadable(); }
    @Override public boolean isReadable(int n) { return buf.isReadable(n); }
    @Override public ByteBuf skipBytes(int n) { buf.skipBytes(n); return this; }
    @Override public byte readByte() { return buf.readByte(); }
    @Override public short readShort() { return Short.reverseBytes(buf.readShort()); }
    @Override public int readInt() { return Integer.reverseBytes(buf.readInt()); }
    @Override public long readLong() { return Long.reverseBytes(buf.readLong()); }
    @Override public ByteBuf readBytes(byte[] to, int start, int n) { buf.readBytes(to, start, n); return this; }
    @Override public ByteBuf writeByte(int value) { buf.writeByte(value); return this; }
    @Override public ByteBuf writeShort(int value) { buf.writeShort(Short.reverseBytes((short) value)); return this; }
    @Override public ByteBuf writeInt(int value) { buf.writeInt(Integer.reverseBytes(value)); return this; }
    @Override public ByteBuf writeLong(long value) { buf.writeLong(Long.reverseBytes(value)); return this; }
    @Override public ByteBuf writeBytes(byte[] from, int start, int n) { buf.writeBytes(from, start, n); return this; }
}
