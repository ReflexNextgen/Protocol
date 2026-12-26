package com.google.common.cache;

public final class CacheBuilder<K, V> {
    private long size = Long.MAX_VALUE;

    public static CacheBuilder<Object, Object> newBuilder() {
        return new CacheBuilder<>();
    }

    public CacheBuilder<K, V> maximumSize(long size) {
        this.size = size;
        return this;
    }

    public CacheBuilder<K, V> maximumWeight(long weight) {
        size = 512;
        return this;
    }

    @SuppressWarnings("unchecked")
    public <A extends K, B extends V> CacheBuilder<A, B> weigher(Weigher<? super A, ? super B> weigher) {
        return (CacheBuilder<A, B>) this;
    }

    public CacheBuilder<K, V> concurrencyLevel(int level) {
        return this;
    }

    public CacheBuilder<K, V> weakKeys() {
        return this;
    }

    public CacheBuilder<K, V> softValues() {
        return this;
    }

    public CacheBuilder<K, V> expireAfterAccess(long time, java.util.concurrent.TimeUnit unit) {
        return this;
    }

    public CacheBuilder<K, V> expireAfterWrite(long time, java.util.concurrent.TimeUnit unit) {
        return this;
    }

    public <A extends K, B extends V> Cache<A, B> build() {
        return new Small<>(size);
    }

    private static final class Small<K, V> implements Cache<K, V> {
        private final java.util.concurrent.ConcurrentHashMap<K, V> map;

        Small(long size) {
            map = new java.util.concurrent.ConcurrentHashMap<K, V>() {
                @Override
                public V put(K key, V value) {
                    if (size() >= size && !containsKey(key)) {
                        remove(entrySet().iterator().next().getKey());
                    }
                    return super.put(key, value);
                }
            };
        }

        public V getIfPresent(Object key) {
            return map.get(key);
        }

        public V get(K key, java.util.concurrent.Callable<? extends V> loader) {
            V value = map.get(key);
            if (value == null) {
                try {
                    value = loader.call();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                map.put(key, value);
            }
            return value;
        }

        public void put(K key, V value) {
            map.put(key, value);
        }

        public void invalidate(Object key) {
            map.remove(key);
        }

        public void invalidateAll() {
            map.clear();
        }

        public long size() {
            return map.size();
        }

        public java.util.concurrent.ConcurrentMap<K, V> asMap() {
            return map;
        }
    }
}
