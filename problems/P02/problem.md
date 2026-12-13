# P02: Concurrent bank transfers

Topic: multithreading, deadlock avoidance

Implement `javareview.p02.Bank`, safe to call from many threads at once.

```java
public Bank(int accounts, long initialBalance)            // accounts are numbered 0..accounts-1
public void transfer(int from, int to, long amount)       // throws InsufficientFundsException (provided, checked)
                                                          // if `from` has less than `amount`
public long balance(int account)
public long total()                                       // sum of all balances, consistent snapshot
```
`amount <= 0` or `from == to` throw IllegalArgumentException; an unknown account throws IndexOutOfBoundsException.
Transfers between the same two accounts in opposite directions may run concurrently and must never deadlock.
Money is never created or lost, and `total()` must never observe a transfer half-done.
Do not lock the whole bank for every transfer (transfers between unrelated accounts must be able to run in parallel).
