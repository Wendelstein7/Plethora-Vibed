package wendelstein7.plethora.core.collections;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Finds everything which is registered for a class, or for one of the classes and interfaces it inherits from.
 *
 * This is needed several times for each call of a method, while the answer is always the same. It may be used from any
 * thread, as long as nothing else is registered in the meantime.
 */
public final class ClassCache<V> {
    private final ConcurrentHashMap<Class<?>, List<V>> cache = new ConcurrentHashMap<>();
    private final Function<Class<?>, Collection<V>> direct;

    /**
     * @param direct Get the values which are registered for exactly this class.
     */
    public ClassCache(Function<Class<?>, Collection<V>> direct) {
        this.direct = direct;
    }

    /** Get the values for a class, starting with those of the class itself. */
    @Nonnull
    public List<V> get(@Nonnull Class<?> klass) {
        List<V> result = cache.get(klass);
        return result != null ? result : cache.computeIfAbsent(klass, this::find);
    }

    private List<V> find(Class<?> root) {
        List<V> result = new ArrayList<>();
        for (Class<?> klass : new ClassIteratorIterable(root)) result.addAll(direct.apply(klass));
        return Collections.unmodifiableList(result);
    }

    /** Must be called whenever something else is registered. */
    public void clear() {
        cache.clear();
    }
}
