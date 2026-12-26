package io.netty.handler.codec;

public class CodecException extends RuntimeException {
    public CodecException() {}
    public CodecException(String m) { super(m); }
    public CodecException(Throwable c) { super(c); }
    public CodecException(String m, Throwable c) { super(m, c); }
}
