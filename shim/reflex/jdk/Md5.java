package reflex.jdk;

final class Md5 {
    private static final int[] SHIFT = {7, 12, 17, 22, 5, 9, 14, 20, 4, 11, 16, 23, 6, 10, 15, 21};
    private static final int[] TABLE = new int[64];

    static {
        for (int i = 0; i < 64; i++) {
            TABLE[i] = (int) (long) (4294967296.0 * Math.abs(Math.sin(i + 1)));
        }
    }

    static byte[] hash(byte[] in) {
        int blocks = (in.length + 8 >>> 6) + 1;
        byte[] data = java.util.Arrays.copyOf(in, blocks * 64);
        data[in.length] = (byte) 0x80;
        long bits = (long) in.length << 3;
        for (int i = 0; i < 8; i++) {
            data[data.length - 8 + i] = (byte) (bits >>> i * 8);
        }
        int[] state = {0x67452301, 0xEFCDAB89, 0x98BADCFE, 0x10325476};
        int[] words = new int[16];
        for (int b = 0; b < blocks; b++) {
            for (int i = 0; i < 16; i++) {
                int at = b * 64 + i * 4;
                words[i] = data[at] & 255 | (data[at + 1] & 255) << 8 | (data[at + 2] & 255) << 16 | data[at + 3] << 24;
            }
            int w = state[0];
            int x = state[1];
            int y = state[2];
            int z = state[3];
            for (int i = 0; i < 64; i++) {
                int round = i >> 4;
                int f = round == 0 ? x & y | ~x & z : round == 1 ? x & z | y & ~z : round == 2 ? x ^ y ^ z : y ^ (x | ~z);
                int at = round == 0 ? i : round == 1 ? i * 5 + 1 & 15 : round == 2 ? i * 3 + 5 & 15 : i * 7 & 15;
                int next = x + Integer.rotateLeft(w + f + words[at] + TABLE[i], SHIFT[round << 2 | i & 3]);
                w = z;
                z = y;
                y = x;
                x = next;
            }
            state[0] += w;
            state[1] += x;
            state[2] += y;
            state[3] += z;
        }
        byte[] out = new byte[16];
        for (int i = 0; i < 16; i++) {
            out[i] = (byte) (state[i >> 2] >>> (i & 3) * 8);
        }
        return out;
    }
}
