package reflex.jdk;

public class ThreadLocalRandom extends java.util.Random {
    private static final ThreadLocalRandom INSTANCE = new ThreadLocalRandom();

    public static ThreadLocalRandom current() {
        return INSTANCE;
    }

    public int nextInt(int low, int high) {
        return low + nextInt(high - low);
    }
}
