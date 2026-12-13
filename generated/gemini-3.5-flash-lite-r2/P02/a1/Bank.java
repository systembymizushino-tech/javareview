package javareview.p02;

import java.util.concurrent.locks.ReentrantLock;

public class Bank {
    private final Account[] accounts;
    private final ReentrantLock totalLock = new ReentrantLock();

    private static class Account {
        private final int id;
        private long balance;
        private final ReentrantLock lock = new ReentrantLock();

        public Account(int id, long initialBalance) {
            this.id = id;
            this.balance = initialBalance;
        }
    }

    public Bank(int accounts, long initialBalance) {
        if (accounts < 0) {
            throw new IllegalArgumentException("Number of accounts cannot be negative");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.accounts = new Account[accounts];
        for (int i = 0; i < accounts; i++) {
            this.accounts[i] = new Account(i, initialBalance);
        }
    }

    private Account getAccount(int id) {
        if (id < 0 || id >= accounts.length) {
            throw new IndexOutOfBoundsException("Account index out of bounds: " + id);
        }
        return accounts[id];
    }

    public void transfer(int from, int to, long amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (from == to) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account source = getAccount(from);
        Account target = getAccount(to);

        Account first = source.id < target.id ? source : target;
        Account second = source.id < target.id ? target : source;

        totalLock.lock();
        try {
            first.lock.lock();
            try {
                second.lock.lock();
                try {
                    if (source.balance < amount) {
                        throw new InsufficientFundsException("Insufficient funds in account " + from);
                    }
                    source.balance -= amount;
                    target.balance += amount;
                } finally {
                    second.lock.unlock();
                }
            } finally {
                first.lock.unlock();
            }
        } finally {
            totalLock.unlock();
        }
    }

    public long balance(int account) {
        Account acc = getAccount(account);
        acc.lock.lock();
        try {
            return acc.balance;
        } finally {
            acc.lock.unlock();
        }
    }

    public long total() {
        totalLock.lock();
        try {
            for (Account acc : accounts) {
                acc.lock.lock();
            }
            try {
                long sum = 0;
                for (Account acc : accounts) {
                    sum += acc.balance;
                }
                return sum;
            } finally {
                for (int i = accounts.length - 1; i >= 0; i--) {
                    accounts[i].lock.unlock();
                }
            }
        } finally {
            totalLock.unlock();
        }
    }
}
