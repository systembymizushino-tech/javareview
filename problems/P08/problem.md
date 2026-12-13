# P08: Typed event bus

Topic: generics, OOP, exception isolation

Implement `javareview.p08.EventBus`.

```java
public <E> Subscription subscribe(Class<E> type, java.util.function.Consumer<? super E> handler)
public int publish(Object event)            // returns how many handlers were invoked
public java.util.List<Throwable> errors()   // exceptions thrown by handlers, in order
// Subscription (provided interface) has void unsubscribe()
```
A handler subscribed to type T receives every event that is an instance of T (subclasses and implemented interfaces
included). Handlers are invoked in subscription order. A handler that throws a RuntimeException does not stop the
others: its exception is recorded in `errors()` and still counts as invoked. A handler may unsubscribe itself or
others, or subscribe new handlers, during `publish`; changes take effect from the next `publish`. `unsubscribe` is
idempotent. Null type, handler or event throw NullPointerException.
