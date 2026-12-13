package javareview.p08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/** publish iterates over a snapshot, so (un)subscribing inside a handler takes effect from the next publish. */
public class EventBus {
    private final class Entry<E> implements Subscription {
        final Class<E> type;
        final Consumer<? super E> handler;
        Entry(Class<E> type, Consumer<? super E> handler) { this.type = type; this.handler = handler; }
        void deliver(Object event) { handler.accept(type.cast(event)); }
        @Override public void unsubscribe() { synchronized (EventBus.this) { entries.remove(this); } }
    }

    private final List<Entry<?>> entries = new ArrayList<>();
    private final List<Throwable> errors = new ArrayList<>();

    public synchronized <E> Subscription subscribe(Class<E> type, Consumer<? super E> handler) {
        Entry<E> e = new Entry<>(Objects.requireNonNull(type, "type"), Objects.requireNonNull(handler, "handler"));
        entries.add(e);
        return e;
    }

    public int publish(Object event) {
        Objects.requireNonNull(event, "event");
        List<Entry<?>> snapshot;
        synchronized (this) { snapshot = new ArrayList<>(entries); }
        int invoked = 0;
        for (Entry<?> e : snapshot) {
            if (e.type != event.getClass()) continue;
            invoked++;
            try {
                e.deliver(event);
            } catch (RuntimeException ex) {
                synchronized (this) { errors.add(ex); }
            }
        }
        return invoked;
    }

    public synchronized List<Throwable> errors() { return List.copyOf(errors); }
}
