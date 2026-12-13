package javareview.p02;

import java.util.concurrent.locks.ReentrantLock;

public class Bank {
    private final Account[] accounts;

    private static class Account {
        private final int id;
        private long balance;
        private final ReentrantLock lock = new ReentrantLock();

        public Account(int id, long initialBalance) {
            this.id = id;
            this.balance = initialBalance;
        }

        public ReentrantLock getLock() {
            return lock;
        }
    }

    public Bank(int accounts, long initialBalance) {
        if (accounts < 0 || initialBalance < 0) {
            throw new IllegalArgumentException("Invalid accounts count or initial balance");
        }
        this.accounts = new Account[accounts];
        for (int i = 0; i < accounts; i++) {
            this.accounts[i] = new Account(i, initialBalance);
        }
    }

    private Account getAccount(int id) {
        if (id < 0 || id >= accounts.length) {
            throw new IndexOutOfBoundsException("Account out of bounds: " + id);
        }
        return accounts[id];
    }

    public void transfer(int fromId, int toId, long amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (fromId == toId) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account from = getAccount(fromId);
        Account to = getAccount(toId);

        // Always lock in a globally consistent order (by account ID) to prevent deadlocks
        Account firstLock = fromId < toId ? from : to;
        Account secondLock = fromId < toId ? to : from;

        firstLock.getLock().lock();
        try {
            secondLock.getLock().lock();
            try {
                if (from.balance < amount) {
                    throw new InsufficientFundsException("Insufficient funds in account " + fromId);
                }
                from.balance -= amount;
                to.balance += amount;
            } finally {
                secondLock.getLock().unlock();
            }
        } finally {
            firstLock.getLock().unlock();
        }
    }

    public long balance(int accountId) {
        Account acc = getAccount(accountId);
        acc.getLock().lock();
        try {
            return acc.balance;
        } finally {
            acc.getLock().unlock();
        }
    }

    public long total() {
        // To compute a consistent snapshot without deadlocking with transfers,
        // we must acquire the locks of all accounts. To avoid deadlocks with other
        // transfers or other total() calls, we lock all accounts in strict ID order.
        for (Account acc : accounts) {
            acc.getLock().lock();
        }
        try {
            long sum = 0;
            for (Account acc : accounts) {
                sum += acc.balance;
            }
            return sum;
        } finally {
            // Unlock in reverse order (good practice, though any order works once all are held)
            for (int i = accounts.length - 1; i >= 0; i--) {
                accounts[i].getLock().unlock();
            }
        }
    }
}
