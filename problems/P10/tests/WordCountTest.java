package javareview.p10;

import static org.junit.jupiter.api.Assertions.*;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class WordCountTest {
    @Test void countsCaseInsensitivelySplittingOnNonLetters() throws Exception {
        Map<String, Long> r = WordCount.count(List.of("The cat, the HAT!", "it's 2 cats"), 2);
        assertEquals(Map.of("the", 2L, "cat", 1L, "hat", 1L, "it", 1L, "s", 1L, "cats", 1L), r);
    }

    @Test void unicodeLettersAndRootLocale() throws Exception {
        assertEquals(Map.of("café", 2L, "title", 1L, "naïve", 1L), WordCount.count(List.of("Café CAFÉ", "TITLE naïve"), 3));
    }

    @Test void edgeCases() throws Exception {
        assertEquals(Map.of(), WordCount.count(List.of(), 4));
        assertEquals(Map.of(), WordCount.count(List.of("", "123 !!"), 4));
        assertEquals(Map.of("a", 3L), WordCount.count(List.of("a", "a", "a"), 10));   // more threads than lines
        assertThrows(IllegalArgumentException.class, () -> WordCount.count(List.of("a"), 0));
    }

    @Test @Timeout(30) void matchesSequentialCountOnLargeInput() throws Exception {
        Random rnd = new Random(42);
        String[] vocab = {"alpha", "beta", "gamma", "delta", "Alpha", "BETA"};
        List<String> lines = new ArrayList<>();
        Map<String, Long> expected = new HashMap<>();
        for (int i = 0; i < 20_000; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < 20; j++) {
                String w = vocab[rnd.nextInt(vocab.length)];
                sb.append(w).append(j % 3 == 0 ? ", " : " ");
                expected.merge(w.toLowerCase(java.util.Locale.ROOT), 1L, Long::sum);
            }
            lines.add(sb.toString());
        }
        for (int t : new int[] {1, 3, 8}) assertEquals(expected, WordCount.count(lines, t), "threads=" + t);
    }

    @Test @Timeout(10) void workerFailureIsRethrownAndPoolShutDown() {
        int before = Thread.activeCount();
        List<String> failing = new AbstractList<>() {
            @Override public String get(int i) { if (i == 7) throw new IllegalStateException("bad line"); return "word"; }
            @Override public int size() { return 10; }
        };
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> WordCount.count(failing, 4));
        assertEquals("bad line", e.getMessage());
        long deadline = System.currentTimeMillis() + 3000;
        while (Thread.activeCount() > before && System.currentTimeMillis() < deadline) Thread.onSpinWait();
        assertTrue(Thread.activeCount() <= before, "worker threads left running: the executor was not shut down");
    }
}
