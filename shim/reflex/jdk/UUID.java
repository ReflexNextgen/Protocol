package reflex.jdk;

public final class UUID implements java.io.Serializable, Comparable<UUID> {
    private static final java.util.Random RANDOM = new java.util.Random();
    private final long most;
    private final long least;

    public UUID(long most, long least) {
        this.most = most;
        this.least = least;
    }

    public static UUID randomUUID() {
        return new UUID(RANDOM.nextLong() & ~0xF000L | 0x4000L, RANDOM.nextLong() & 0x3FFFFFFFFFFFFFFFL | 0x8000000000000000L);
    }

    public static UUID nameUUIDFromBytes(byte[] name) {
        byte[] hash = Md5.hash(name);
        hash[6] = (byte) (hash[6] & 0x0F | 0x30);
        hash[8] = (byte) (hash[8] & 0x3F | 0x80);
        long most = 0;
        long least = 0;
        for (int i = 0; i < 8; i++) {
            most = most << 8 | hash[i] & 255;
            least = least << 8 | hash[i + 8] & 255;
        }
        return new UUID(most, least);
    }

    public static UUID fromString(String text) {
        String[] parts = text.split("-");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid UUID string: " + text);
        }
        long most = (Long.parseLong(parts[0], 16) & 0xFFFFFFFFL) << 32 | (Long.parseLong(parts[1], 16) & 0xFFFF) << 16 | Long.parseLong(parts[2], 16) & 0xFFFF;
        long least = (Long.parseLong(parts[3], 16) & 0xFFFF) << 48 | Long.parseLong(parts[4], 16) & 0xFFFFFFFFFFFFL;
        return new UUID(most, least);
    }

    public long getMostSignificantBits() {
        return most;
    }

    public long getLeastSignificantBits() {
        return least;
    }

    public int version() {
        return (int) (most >> 12 & 15);
    }

    private static String hex(long value, int digits) {
        String text = Long.toHexString(value & (1L << digits * 4) - 1);
        while (text.length() < digits) {
            text = "0" + text;
        }
        return text;
    }

    @Override
    public String toString() {
        return hex(most >> 32, 8) + "-" + hex(most >> 16, 4) + "-" + hex(most, 4) + "-" + hex(least >> 48, 4) + "-" + hex(least, 12);
    }

    @Override
    public int hashCode() {
        long mixed = most ^ least;
        return (int) (mixed >> 32) ^ (int) mixed;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof UUID && ((UUID) other).most == most && ((UUID) other).least == least;
    }

    @Override
    public int compareTo(UUID other) {
        int first = Long.compare(most, other.most);
        return first != 0 ? first : Long.compare(least, other.least);
    }
}
