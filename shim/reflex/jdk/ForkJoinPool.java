package reflex.jdk;

public class ForkJoinPool implements ExecutorService {
    public static final ForkJoinPool$ForkJoinWorkerThreadFactory defaultForkJoinWorkerThreadFactory = null;

    public ForkJoinPool(int threads, ForkJoinPool$ForkJoinWorkerThreadFactory factory, Thread.UncaughtExceptionHandler handler, boolean async) {
    }

    public static ForkJoinPool getPool() {
        return null;
    }

    public static ForkJoinPool current() {
        return null;
    }

    public int getParallelism() {
        return 1;
    }

    public static int getCommonPoolParallelism() {
        return 1;
    }

    public void execute(Runnable task) {
        task.run();
    }

    public void shutdown() {
    }
}
