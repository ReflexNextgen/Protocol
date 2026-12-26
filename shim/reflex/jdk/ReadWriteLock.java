package reflex.jdk;

public interface ReadWriteLock {
    Lock readLock();

    Lock writeLock();
}
