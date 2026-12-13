package javareview.p08;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class EventBus {

    private static final class HandlerRegistration<E> implements Subscription {
        private final Class<E> type;
        private final Consumer<? super E> handler;
        private final List<HandlerRegistration<?>> registry;
        private boolean active = true;

        private HandlerRegistration(Class<E> type, Consumer<? super E> handler, List<HandlerRegistration<?>> registry) {
            this.type = type;
            this.handler = handler;
            this.registry = registry;
        }

        @Override
        public void unsubscribe() {
            if (active) {
                active = false;
                registry.remove(this);
            }
        }
    }

    // Using CopyOnWriteArrayList so structural modifications during publish (via subscribe/unsubscribe)
    // are safely handled, but we also ensure concurrent-safe isolation for errors.
    private final List<HandlerRegistration<?>> registrations = new CopyOnWriteArrayList<>();
    private final List<Throwable> capturedErrors = Collections.synchronizedList(new ArrayList<>());

    public <E> Subscription subscribe(Class<E> type, Consumer<? super E> handler) {
        Objects.requireNonNull(type, "Type cannot be null");
        Objects.requireNonNull(handler, "Handler cannot be null");

        HandlerRegistration<E> registration = new HandlerRegistration<>(type, handler, registrations);
        registrations.add(registration);
        return registration;
    }

    public int publish(Object event) {
        Objects.requireNonNull(event, "Event cannot be null");

        int invokedCount = 0;
        // Snapshot the current registrations to respect subscription order and prevent
        // infinite loops or concurrent modification issues if handlers mutate the list.
        List<HandlerRegistration<?>> snapshot = new ArrayList<>(registrations);

        for (HandlerRegistration<?> reg : snapshot) {
            // Check if still active (might have been unsubscribed before this execution in this publish)
            if (!reg.active) {
                continue;
            }

            if (reg.type.isInstance(event)) {
                invokedCount++;
                try {
                    @SuppressWarnings("unchecked")
                    Consumer<Object> castedHandler = (Consumer<Object>) reg.handler;
                    castedHandler.accept(event);
                } catch (Throwable t) {
                    capturedErrors.add(t);
                }
            }
        }

        return invokedCount;
    }

    public List<Throwable> errors() {
        synchronized (capturedErrors) {
            return new ArrayList<>(capturedErrors);
        }
    }
}
