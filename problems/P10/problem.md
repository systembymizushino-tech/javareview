# P10: Parallel word count

Topic: ExecutorService, concurrent maps

Implement `javareview.p10.WordCount.count`.

```java
public static java.util.Map<String, Long> count(java.util.List<String> lines, int threads) throws InterruptedException
```
Words are maximal runs of letters (`Character.isLetter`), compared case-insensitively (`toLowerCase(Locale.ROOT)`).
Split the lines across `threads` worker threads using an ExecutorService. The result must equal a sequential count.
The executor must always be shut down, also when a worker fails (then rethrow the failure's cause if it is a
RuntimeException, otherwise wrap it in a RuntimeException). `threads < 1` throws IllegalArgumentException; an empty
list gives an empty map.
