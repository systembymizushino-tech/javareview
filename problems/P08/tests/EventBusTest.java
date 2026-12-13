package javareview.p08;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventBusTest {
    interface Shape {}
    record Circle(int r) implements Shape {}
    record Square(int s) implements Shape {}

    @Test void deliversByTypeIncludingSupertypesAndInterfaces() {
        EventBus bus = new EventBus();
        List<String> log = new ArrayList<>();
        bus.subscribe(Circle.class, c -> log.add("circle " + c.r()));
        bus.subscribe(Shape.class, s -> log.add("shape"));
        bus.subscribe(Object.class, o -> log.add("object"));
        bus.subscribe(Square.class, s -> log.add("square"));
        assertEquals(3, bus.publish(new Circle(2)));
        assertEquals(List.of("circle 2", "shape", "object"), log);
    }

    @Test void throwingHandlerDoesNotStopOthersAndIsRecorded() {
        EventBus bus = new EventBus();
        List<String> log = new ArrayList<>();
        RuntimeException boom = new IllegalStateException("boom");
        bus.subscribe(String.class, s -> { throw boom; });
        bus.subscribe(String.class, s -> log.add(s));
        assertEquals(2, bus.publish("hi"));
        assertEquals(List.of("hi"), log);
        assertEquals(List.of(boom), bus.errors());
    }

    @Test void unsubscribeIsIdempotentAndStopsDelivery() {
        EventBus bus = new EventBus();
        List<String> log = new ArrayList<>();
        Subscription sub = bus.subscribe(String.class, log::add);
        bus.publish("a");
        sub.unsubscribe();
        sub.unsubscribe();
        assertEquals(0, bus.publish("b"));
        assertEquals(List.of("a"), log);
    }

    @Test void sameHandlerSubscribedTwiceIsTwoSubscriptions() {
        EventBus bus = new EventBus();
        List<String> log = new ArrayList<>();
        java.util.function.Consumer<String> h = log::add;
        Subscription first = bus.subscribe(String.class, h);
        bus.subscribe(String.class, h);
        first.unsubscribe();
        assertEquals(1, bus.publish("x"));
    }

    @Test void changesDuringPublishTakeEffectNextTime() {
        EventBus bus = new EventBus();
        List<String> log = new ArrayList<>();
        Subscription[] second = new Subscription[1];
        bus.subscribe(String.class, s -> {
            log.add("first " + s);
            second[0].unsubscribe();                                  // remove a later handler mid-publish
            bus.subscribe(String.class, t -> log.add("late " + t));   // add one mid-publish
        });
        second[0] = bus.subscribe(String.class, s -> log.add("second " + s));
        assertEquals(2, bus.publish("1"));
        assertEquals(List.of("first 1", "second 1"), log);
        log.clear();
        bus.publish("2");
        assertTrue(log.contains("late 2") && !log.contains("second 2"), log.toString());
    }

    @Test void nullsRejected() {
        EventBus bus = new EventBus();
        assertThrows(NullPointerException.class, () -> bus.subscribe(null, o -> { }));
        assertThrows(NullPointerException.class, () -> bus.subscribe(String.class, null));
        assertThrows(NullPointerException.class, () -> bus.publish(null));
    }
}
