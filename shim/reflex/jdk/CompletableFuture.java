package reflex.jdk;

import java.util.concurrent.Executor;
import java.util.function.BiConsumer;

public class CompletableFuture<T> {
    private Throwable error;

    public static CompletableFuture<Void> runAsync(Runnable task, Executor executor) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        try {
            task.run();
        } catch (Throwable e) {
            future.error = e;
        }
        return future;
    }

    public CompletableFuture<Void> thenRunAsync(Runnable task, Executor executor) {
        if (error != null) {
            CompletableFuture<Void> failed = new CompletableFuture<>();
            failed.error = error;
            return failed;
        }
        return runAsync(task, executor);
    }

    public CompletableFuture<T> whenComplete(BiConsumer<? super T, ? super Throwable> action) {
        action.accept(null, error);
        return this;
    }

    public boolean isDone() {
        return true;
    }

    public T join() {
        if (error != null) {
            throw new RuntimeException(error);
        }
        return null;
    }
}
