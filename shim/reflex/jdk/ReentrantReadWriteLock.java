package reflex.jdk;

public class ReentrantReadWriteLock implements ReadWriteLock {
    private static final Lock NONE = new Lock() {
        public void lock() {
        }

        public void unlock() {
        }
    };

    public Lock readLock() {
        return NONE;
    }

    public Lock writeLock() {
        return NONE;
    }
}
