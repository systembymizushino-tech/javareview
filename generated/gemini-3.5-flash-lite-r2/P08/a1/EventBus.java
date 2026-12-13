package javareview.p08;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class EventBus {

    private static class Entry {
        final Class<?> type;
        final Consumer<Object> handler;
        boolean active = true;

        @SuppressWarnings("unchecked")
        <E> Entry(Class<E> type, Consumer<? super E> handler) {
            this.type = type;
            this.handler = (Consumer<Object>) handler;
        }
    }

    private final List<Entry> entries = new CopyOnWriteArrayList<>();
    private final List<Throwable> capturedErrors = Collections.synchronizedList(new ArrayList<>());

    public <E> Subscription subscribe(Class<E> type, Consumer<? super E> handler) {
        Objects.requireNonNull(type, "type cannot be null");
        Objects.requireNonNull(handler, "handler cannot be null");

        Entry entry = new Entry(type, handler);
        entries.add(entry);

        return new Subscription() {
            @Override
            public void unsubscribe() {
                entry.active = false;
            }
        };
    }

    public int publish(Object event) {
        Objects.requireNonNull(event, "event cannot be null");

        int invokedCount = 0;
        for (Entry entry : entries) {
            if (!entry.active) {
                continue;
            }
            if (entry.type.isInstance(event)) {
                invokedCount++;
                try {
                    entry.handler.accept(event);
                } catch (Throwable t) {
                    capturedErrors.add(t);
                }
            }
        }
        return invokedCount;
    }

    public List<Throwable> errors() {
        return new ArrayList<>(capturedErrors);
    }
}
