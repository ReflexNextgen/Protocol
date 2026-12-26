package io.netty.util;

public interface ReferenceCounted {
    int refCnt();
    boolean release();
}
