package reflex.jdk;

public class Extra {
    public static void Thread_onSpinWait() {
    }

    public static int Arrays_compare(byte[] a, int aFrom, int aTo, byte[] b, int bFrom, int bTo) {
        for (int i = aFrom, j = bFrom; i < aTo && j < bTo; i++, j++) {
            if (a[i] != b[j]) {
                return a[i] - b[j];
            }
        }
        return (aTo - aFrom) - (bTo - bFrom);
    }

    public static void ByteArrayOutputStream_writeBytes(java.io.ByteArrayOutputStream out, byte[] bytes) {
        out.write(bytes, 0, bytes.length);
    }

    public static java.util.stream.IntStream StreamSupport_intStream(java.util.Spliterator.OfInt from, boolean parallel) {
        java.util.stream.IntStream.Builder all = java.util.stream.IntStream.builder();
        from.forEachRemaining((int value) -> all.add(value));
        return all.build();
    }

    public static boolean Class_isAnonymousClass(Class<?> type) {
        return false;
    }
}
