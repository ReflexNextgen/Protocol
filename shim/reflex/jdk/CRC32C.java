package reflex.jdk;

public class CRC32C implements java.util.zip.Checksum {
    private static final int[] TABLE = new int[256];
    private int crc = -1;

    static {
        for (int i = 0; i < 256; i++) {
            int value = i;
            for (int bit = 0; bit < 8; bit++) {
                value = (value & 1) != 0 ? value >>> 1 ^ 0x82F63B78 : value >>> 1;
            }
            TABLE[i] = value;
        }
    }

    public void update(int b) {
        crc = crc >>> 8 ^ TABLE[(crc ^ b) & 255];
    }

    public void update(byte[] bytes) {
        update(bytes, 0, bytes.length);
    }

    public void update(byte[] bytes, int from, int length) {
        for (int i = from; i < from + length; i++) {
            update(bytes[i]);
        }
    }

    public long getValue() {
        return ~crc & 0xFFFFFFFFL;
    }

    public void reset() {
        crc = -1;
    }
}
