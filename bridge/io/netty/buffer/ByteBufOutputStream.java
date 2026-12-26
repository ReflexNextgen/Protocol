package io.netty.buffer;

import java.io.IOException;
import java.io.OutputStream;

public class ByteBufOutputStream extends OutputStream implements java.io.DataOutput {
    private final ByteBuf buf;
    private final java.io.DataOutputStream out = new java.io.DataOutputStream(this);
    public ByteBufOutputStream(ByteBuf buf) { this.buf = buf; }
    @Override public void write(int b) { buf.writeByte(b); }
    @Override public void write(byte[] b) { buf.writeBytes(b); }
    @Override public void write(byte[] b, int start, int n) { buf.writeBytes(b, start, n); }
    public void writeBoolean(boolean v) { buf.writeBoolean(v); }
    public void writeByte(int v) { buf.writeByte(v); }
    public void writeShort(int v) { buf.writeShort(v); }
    public void writeChar(int v) { buf.writeShort(v); }
    public void writeInt(int v) { buf.writeInt(v); }
    public void writeLong(long v) { buf.writeLong(v); }
    public void writeFloat(float v) { buf.writeFloat(v); }
    public void writeDouble(double v) { buf.writeDouble(v); }
    public void writeBytes(String s) throws IOException { out.writeBytes(s); }
    public void writeChars(String s) throws IOException { out.writeChars(s); }
    public void writeUTF(String s) throws IOException { out.writeUTF(s); }
}
