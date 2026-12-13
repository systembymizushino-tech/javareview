package javareview.p02;

import java.util.concurrent.locks.ReentrantLock;

/**
 * One lock per account. A transfer locks both accounts in a fixed global order (lower index first), so two opposite
 * transfers can never each hold one lock while waiting for the other. total() takes every lock in the same order,
 * so it never sees money in flight.
 */
public class Bank {
    private final long[] balances;
    private final ReentrantLock[] locks;

    public Bank(int accounts, long initialBalance) {
        if (accounts < 1) throw new IllegalArgumentException("need at least one account");
        if (initialBalance < 0) throw new IllegalArgumentException("negative initial balance");
        balances = new long[accounts];
        locks = new ReentrantLock[accounts];
        for (int i = 0; i < accounts; i++) {
            balances[i] = initialBalance;
            locks[i] = new ReentrantLock();
        }
    }

    public void transfer(int from, int to, long amount) throws InsufficientFundsException {
        check(from);
        check(to);
        if (from == to) throw new IllegalArgumentException("from == to");
        if (amount <= 0) throw new IllegalArgumentException("amount must be positive");
        ReentrantLock first = locks[Math.min(from, to)], second = locks[Math.max(from, to)];
        first.lock();
        try {
            second.lock();
            try {
                if (balances[from] < amount) {
                    throw new InsufficientFundsException("account " + from + " has " + balances[from]);
                }
                balances[from] -= amount;
                balances[to] += amount;
            } finally {
                second.unlock();
            }
        } finally {
            first.unlock();
        }
    }

    public long balance(int account) {
        check(account);
        locks[account].lock();
        try {
            return balances[account];
        } finally {
            locks[account].unlock();
        }
    }

    public long total() {
        int locked = 0;
        try {
            for (; locked < locks.length; locked++) locks[locked].lock();
            long sum = 0;
            for (long b : balances) sum += b;
            return sum;
        } finally {
            for (int i = locked - 1; i >= 0; i--) locks[i].unlock();
        }
    }

    private void check(int account) {
        if (account < 0 || account >= balances.length) throw new IndexOutOfBoundsException("account " + account);
    }
}
