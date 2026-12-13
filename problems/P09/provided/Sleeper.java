package javareview.p09;

import java.time.Duration;

public interface Sleeper {
    void sleep(Duration d) throws InterruptedException;
}
