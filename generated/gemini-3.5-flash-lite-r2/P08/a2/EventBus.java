package javareview.p08;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class EventBus {

    private static final class RegisteredHandler<E> {
        private final Class<E> type;
        private final Consumer<? super E> handler;
        private boolean active = true;

        private RegisteredHandler(Class<E> type, Consumer<? super E> handler) {
            this.type = type;
            this.handler = handler;
        }
    }

    private final List<RegisteredHandler<?>> handlers = new CopyOnWriteArrayList<>();
    private final List<Throwable> caughtErrors = new ArrayList<>();

    public <E> Subscription subscribe(Class<E> type, Consumer<? super E> handler) {
        Objects.requireNonNull(type, "type cannot be null");
        Objects.requireNonNull(handler, "handler cannot be null");

        RegisteredHandler<E> reg = new RegisteredHandler<>(type, handler);
        handlers.add(reg);

        return new Subscription() {
            @Override
            public void unsubscribe() {
                reg.active = false;
            }
        };
    }

    public int publish(Object event) {
        Objects.requireNonNull(event, "event cannot be null");

        int invokedCount = 0;

        for (RegisteredHandler<?> reg : handlers) {
            if (!reg.active) {
                continue;
            }

            if (reg.type.isInstance(event)) {
                invokedCount++;
                try {
                    @SuppressWarnings("unchecked")
                    Consumer<Object> h = (Consumer<Object>) reg.handler;
                    h.accept(event);
                } catch (Throwable t) {
                    synchronized (caughtErrors) {
                        caughtErrors.add(t);
                    }
                }
            }
        }

        return invokedCount;
    }

    public List<Throwable> errors() {
        synchronized (caughtErrors) {
            return new ArrayList<>(caughtErrors);
        }
    }
}
