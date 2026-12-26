package io.netty.buffer;

import io.netty.util.ReferenceCounted;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.Arrays;

public class ByteBuf implements ReferenceCounted, Comparable<ByteBuf> {
    private byte[] data;
    private int offset;
    private int cap;
    private boolean fixed;
    private int r;
    private int w;
    private int markR;
    private int markW;
    private int refs = 1;

    ByteBuf(int size) {
        data = new byte[size];
        cap = size;
    }

    ByteBuf(byte[] bytes) {
        data = bytes;
        cap = bytes.length;
        w = cap;
    }

    private ByteBuf(byte[] bytes, int offset, int length) {
        data = bytes;
        this.offset = offset;
        cap = length;
        w = length;
        fixed = true;
    }

    private int need(int n) {
        if (n < 0 || w - r < n) {
            throw new IndexOutOfBoundsException("readerIndex(" + r + ") + length(" + n + ") exceeds writerIndex(" + w + ")");
        }
        int at = offset + r;
        r += n;
        return at;
    }

    private int room(int n) {
        ensureWritable(n);
        int at = offset + w;
        w += n;
        return at;
    }

    private void check(int index, int n) {
        if (index < 0 || n < 0 || index + n > cap) {
            throw new IndexOutOfBoundsException("index: " + index + ", length: " + n + " (expected: range(0, " + cap + "))");
        }
    }

    public ByteBuf ensureWritable(int n) {
        if (w + n > cap) {
            if (fixed) {
                throw new IndexOutOfBoundsException("buffer is full");
            }
            cap = Math.max(w + n, Math.max(64, cap * 2));
            data = Arrays.copyOf(data, cap);
        }
        return this;
    }

    public ByteBufAllocator alloc() { return ByteBufAllocator.DEFAULT; }
    public int capacity() { return cap; }
    public int maxCapacity() { return fixed ? cap : Integer.MAX_VALUE; }
    public boolean isDirect() { return false; }
    public boolean hasMemoryAddress() { return false; }
    public boolean hasArray() { return true; }
    public byte[] array() { return data; }
    public int arrayOffset() { return offset; }
    public int readerIndex() { return r; }
    public int writerIndex() { return w; }

    public ByteBuf readerIndex(int index) {
        if (index < 0 || index > w) {
            throw new IndexOutOfBoundsException("readerIndex: " + index);
        }
        r = index;
        return this;
    }

    public ByteBuf writerIndex(int index) {
        if (index < r || index > cap) {
            throw new IndexOutOfBoundsException("writerIndex: " + index);
        }
        w = index;
        return this;
    }

    public ByteBuf setIndex(int reader, int writer) {
        if (reader < 0 || reader > writer || writer > cap) {
            throw new IndexOutOfBoundsException("setIndex: " + reader + ", " + writer);
        }
        r = reader;
        w = writer;
        return this;
    }

    public ByteBuf clear() { r = w = 0; return this; }
    public ByteBuf markReaderIndex() { markR = r; return this; }
    public ByteBuf resetReaderIndex() { r = markR; return this; }
    public ByteBuf markWriterIndex() { markW = w; return this; }
    public ByteBuf resetWriterIndex() { w = markW; return this; }
    public int readableBytes() { return w - r; }
    public int writableBytes() { return cap - w; }
    public boolean isReadable() { return w > r; }
    public boolean isReadable(int n) { return w - r >= n; }
    public boolean isWritable() { return cap > w; }
    public ByteBuf skipBytes(int n) { need(n); return this; }

    public byte readByte() { return data[need(1)]; }
    public short readUnsignedByte() { return (short) (data[need(1)] & 255); }
    public boolean readBoolean() { return data[need(1)] != 0; }

    public short readShort() {
        int at = need(2);
        int value = (data[at] & 255) << 8 | data[at + 1] & 255;
        return (short) value;
    }

    public int readUnsignedShort() { return readShort() & 0xFFFF; }
    public char readChar() { return (char) readShort(); }

    public int readMedium() {
        int at = need(3);
        return data[at] << 16 | (data[at + 1] & 255) << 8 | data[at + 2] & 255;
    }

    public int readInt() {
        return int4(need(4));
    }

    private int int4(int at) {
        return data[at] << 24 | (data[at + 1] & 255) << 16 | (data[at + 2] & 255) << 8 | data[at + 3] & 255;
    }

    public long readUnsignedInt() { return readInt() & 0xFFFFFFFFL; }

    public long readLong() {
        int at = need(8);
        return (long) int4(at) << 32 | int4(at + 4) & 0xFFFFFFFFL;
    }

    public float readFloat() { return Float.intBitsToFloat(readInt()); }
    public double readDouble() { return Double.longBitsToDouble(readLong()); }

    public ByteBuf readBytes(byte[] to) { return readBytes(to, 0, to.length); }

    public ByteBuf readBytes(byte[] to, int start, int n) {
        System.arraycopy(data, need(n), to, start, n);
        return this;
    }

    public ByteBuf readBytes(int n) {
        byte[] bytes = new byte[n];
        readBytes(bytes);
        return new ByteBuf(bytes);
    }

    public ByteBuf readBytes(ByteBuf to) { return readBytes(to, to.writableBytes()); }

    public ByteBuf readBytes(ByteBuf to, int n) {
        int at = need(n);
        to.writeBytes(data, at, n);
        return this;
    }

    public ByteBuf readSlice(int n) { return new ByteBuf(data, need(n), n); }
    public ByteBuf readRetainedSlice(int n) { return readSlice(n); }
    public ByteBuf slice() { return new ByteBuf(data, offset + r, w - r); }
    public ByteBuf slice(int index, int n) { check(index, n); return new ByteBuf(data, offset + index, n); }
    public ByteBuf duplicate() { ByteBuf b = new ByteBuf(data, offset, cap); b.setIndex(r, w); return b; }
    public ByteBuf copy() { return copy(r, w - r); }

    public ByteBuf copy(int index, int n) {
        check(index, n);
        return new ByteBuf(Arrays.copyOfRange(data, offset + index, offset + index + n));
    }

    public byte getByte(int index) { check(index, 1); return data[offset + index]; }
    public short getUnsignedByte(int index) { return (short) (getByte(index) & 255); }
    public int getInt(int index) { check(index, 4); return int4(offset + index); }

    public ByteBuf getBytes(int index, byte[] to) { return getBytes(index, to, 0, to.length); }

    public ByteBuf getBytes(int index, byte[] to, int start, int n) {
        check(index, n);
        System.arraycopy(data, offset + index, to, start, n);
        return this;
    }

    public ByteBuf setByte(int index, int value) { check(index, 1); data[offset + index] = (byte) value; return this; }

    public ByteBuf writeByte(int value) { int at = room(1); data[at] = (byte) value; return this; }
    public ByteBuf writeBoolean(boolean value) { return writeByte(value ? 1 : 0); }

    public ByteBuf writeShort(int value) {
        int at = room(2);
        data[at] = (byte) (value >> 8);
        data[at + 1] = (byte) value;
        return this;
    }

    public ByteBuf writeChar(int value) { return writeShort(value); }

    public ByteBuf writeMedium(int value) {
        int at = room(3);
        data[at] = (byte) (value >> 16);
        data[at + 1] = (byte) (value >> 8);
        data[at + 2] = (byte) value;
        return this;
    }

    public ByteBuf writeInt(int value) {
        put4(room(4), value);
        return this;
    }

    private void put4(int at, int value) {
        data[at] = (byte) (value >> 24);
        data[at + 1] = (byte) (value >> 16);
        data[at + 2] = (byte) (value >> 8);
        data[at + 3] = (byte) value;
    }

    public ByteBuf writeLong(long value) {
        int at = room(8);
        put4(at, (int) (value >> 32));
        put4(at + 4, (int) value);
        return this;
    }

    public ByteBuf writeFloat(float value) { return writeInt(Float.floatToIntBits(value)); }
    public ByteBuf writeDouble(double value) { return writeLong(Double.doubleToLongBits(value)); }
    public ByteBuf writeBytes(byte[] from) { return writeBytes(from, 0, from.length); }

    public ByteBuf writeBytes(byte[] from, int start, int n) {
        int at = room(n);
        System.arraycopy(from, start, data, at, n);
        return this;
    }

    public ByteBuf writeBytes(ByteBuf from) { return writeBytes(from, from.readableBytes()); }

    public ByteBuf writeBytes(ByteBuf from, int n) {
        int at = from.need(n);
        return writeBytes(from.data, at, n);
    }

    public ByteBuf writeBytes(ByteBuf from, int index, int n) {
        from.check(index, n);
        return writeBytes(from.data, from.offset + index, n);
    }

    public ByteBuf writeBytes(ByteBuffer from) {
        byte[] bytes = new byte[from.remaining()];
        from.get(bytes);
        return writeBytes(bytes);
    }

    public int writeBytes(InputStream in, int n) throws IOException {
        byte[] bytes = new byte[n];
        int got = in.read(bytes, 0, n);
        if (got > 0) {
            writeBytes(bytes, 0, got);
        }
        return got;
    }

    public ByteBuf readBytes(OutputStream out, int n) throws IOException {
        out.write(data, need(n), n);
        return this;
    }

    public ByteBuf writeZero(int n) { int at = room(n); Arrays.fill(data, at, at + n, (byte) 0); return this; }

    public int writeCharSequence(CharSequence text, Charset charset) {
        byte[] bytes = text.toString().getBytes(charset);
        writeBytes(bytes);
        return bytes.length;
    }

    public CharSequence readCharSequence(int n, Charset charset) { return new String(data, need(n), n, charset); }
    public String toString(Charset charset) { return new String(data, offset + r, w - r, charset); }

    public String toString(int index, int n, Charset charset) {
        check(index, n);
        return new String(data, offset + index, n, charset);
    }

    public ByteBuf order(ByteOrder order) { return order == ByteOrder.LITTLE_ENDIAN ? new Swapped(this) : this; }

    public ByteOrder order() { return ByteOrder.BIG_ENDIAN; }
    public int nioBufferCount() { return 1; }
    public ByteBuffer internalNioBuffer(int index, int n) { check(index, n); return ByteBuffer.wrap(data, offset + index, n); }

    public ByteBuf setShort(int index, int value) {
        check(index, 2);
        data[offset + index] = (byte) (value >> 8);
        data[offset + index + 1] = (byte) value;
        return this;
    }

    public ByteBuffer nioBuffer() { return ByteBuffer.wrap(data, offset + r, w - r); }
    public int refCnt() { return refs; }
    public ByteBuf retain() { refs++; return this; }
    public ByteBuf retain(int n) { refs += n; return this; }
    public ByteBuf touch() { return this; }
    public boolean release() { return --refs == 0; }
    public boolean release(int n) { refs -= n; return refs == 0; }
    public ByteBuf unwrap() { return null; }

    @Override
    public int compareTo(ByteBuf other) {
        return Arrays.compare(data, offset + r, offset + w, other.data, other.offset + other.r, other.offset + other.w);
    }

    @Override
    public boolean equals(Object other) { return other instanceof ByteBuf && compareTo((ByteBuf) other) == 0; }

    @Override
    public int hashCode() {
        int hash = 1;
        for (int i = r; i < w; i++) {
            hash = 31 * hash + data[offset + i];
        }
        return hash;
    }
}
