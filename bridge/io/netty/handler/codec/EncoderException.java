package io.netty.handler.codec;

public class EncoderException extends CodecException {
    public EncoderException() {}
    public EncoderException(String m) { super(m); }
    public EncoderException(Throwable c) { super(c); }
    public EncoderException(String m, Throwable c) { super(m, c); }
}
