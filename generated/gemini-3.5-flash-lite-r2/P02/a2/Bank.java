package javareview.p02;

import java.util.concurrent.locks.ReentrantLock;

public class Bank {
    private final ReentrantLock[] locks;
    private final long[] balances;

    public Bank(int accounts, long initialBalance) {
        if (accounts < 0) {
            throw new IllegalArgumentException("Number of accounts cannot be negative.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }

        locks = new ReentrantLock[accounts];
        balances = new long[accounts];

        for (int i = 0; i < accounts; i++) {
            locks[i] = new ReentrantLock();
            balances[i] = initialBalance;
        }
    }

    private void validateAccount(int account) {
        if (account < 0 || account >= balances.length) {
            throw new IndexOutOfBoundsException("Account index out of bounds: " + account);
        }
    }

    public void transfer(int from, int to, long amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive.");
        }
        if (from == to) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }

        validateAccount(from);
        validateAccount(to);

        ReentrantLock firstLock = (from < to) ? locks[from] : locks[to];
        ReentrantLock secondLock = (from < to) ? locks[to] : locks[from];

        firstLock.lock();
        try {
            secondLock.lock();
            try {
                if (balances[from] < amount) {
                    throw new InsufficientFundsException("Insufficient funds in account " + from);
                }
                balances[from] -= amount;
                balances[to] += amount;
            } finally {
                secondLock.unlock();
            }
        } finally {
            firstLock.unlock();
        }
    }

    public long balance(int account) {
        validateAccount(account);
        ReentrantLock lock = locks[account];
        lock.lock();
        try {
            return balances[account];
        } finally {
            lock.unlock();
        }
    }

    public long total() {
        // Lock all accounts in order to get a consistent snapshot
        for (ReentrantLock lock : locks) {
            lock.lock();
        }
        try {
            long sum = 0;
            for (long balance : balances) {
                sum += balance;
            }
            return sum;
        } finally {
            for (int i = locks.length - 1; i >= 0; i--) {
                locks[i].unlock();
            }
        }
    }
}
