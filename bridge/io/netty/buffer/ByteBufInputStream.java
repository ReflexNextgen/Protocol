package io.netty.buffer;

import java.io.InputStream;

public class ByteBufInputStream extends InputStream implements java.io.DataInput {
    private final ByteBuf buf;
    private final java.io.DataInputStream in = new java.io.DataInputStream(this);
    public ByteBufInputStream(ByteBuf buf) { this.buf = buf; }
    @Override public int available() { return buf.readableBytes(); }
    @Override public int read() { return buf.isReadable() ? buf.readByte() & 255 : -1; }
    @Override public int read(byte[] to, int start, int n) {
        if (!buf.isReadable()) { return n == 0 ? 0 : -1; }
        n = Math.min(n, buf.readableBytes());
        buf.readBytes(to, start, n);
        return n;
    }
    public void readFully(byte[] to) { buf.readBytes(to); }
    public void readFully(byte[] to, int start, int n) { buf.readBytes(to, start, n); }
    public int skipBytes(int n) { n = Math.min(n, buf.readableBytes()); buf.skipBytes(n); return n; }
    public boolean readBoolean() { return buf.readBoolean(); }
    public byte readByte() { return buf.readByte(); }
    public int readUnsignedByte() { return buf.readUnsignedByte(); }
    public short readShort() { return buf.readShort(); }
    public int readUnsignedShort() { return buf.readUnsignedShort(); }
    public char readChar() { return buf.readChar(); }
    public int readInt() { return buf.readInt(); }
    public long readLong() { return buf.readLong(); }
    public float readFloat() { return buf.readFloat(); }
    public double readDouble() { return buf.readDouble(); }
    public String readLine() { throw new UnsupportedOperationException(); }
    public String readUTF() throws java.io.IOException { return in.readUTF(); }
}
