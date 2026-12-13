# P03: Bounded blocking buffer

Topic: multithreading, wait/notify

Implement `javareview.p03.BoundedBuffer<T>` without using `java.util.concurrent` collections or locks
(use `synchronized`, `wait` and `notify`/`notifyAll`).

```java
public BoundedBuffer(int capacity)           // IllegalArgumentException if capacity < 1
public void put(T item) throws InterruptedException   // blocks while full; NullPointerException for null
public T take() throws InterruptedException           // blocks while empty; FIFO order
public int size()
```
Must work with many producers and many consumers at once: no lost or duplicated items, no deadlock, and a blocked
thread must respond to interruption by throwing InterruptedException.
