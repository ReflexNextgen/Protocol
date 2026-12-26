package io.netty.handler.codec;

public class DecoderException extends CodecException {
    public DecoderException() {}
    public DecoderException(String m) { super(m); }
    public DecoderException(Throwable c) { super(c); }
    public DecoderException(String m, Throwable c) { super(m, c); }
}
