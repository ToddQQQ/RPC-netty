package com.rip.rpc.compress;

public interface Compress {
    byte[] compress(byte[] data);
    byte[] decompress(byte[] data);

}
