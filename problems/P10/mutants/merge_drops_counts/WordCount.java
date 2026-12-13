package javareview.p10;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Each worker counts its own slice into a private map; the maps are merged at the end, so no shared mutable state. */
public final class WordCount {
    private WordCount() {}

    public static Map<String, Long> count(List<String> lines, int threads) throws InterruptedException {
        if (threads < 1) throw new IllegalArgumentException("threads must be at least 1");
        if (lines.isEmpty()) return new HashMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            int chunk = (lines.size() + threads - 1) / threads;
            List<Future<Map<String, Long>>> parts = new ArrayList<>();
            for (int from = 0; from < lines.size(); from += chunk) {
                List<String> slice = lines.subList(from, Math.min(lines.size(), from + chunk));
                parts.add(pool.submit(() -> countSlice(slice)));
            }
            Map<String, Long> total = new HashMap<>();
            for (Future<Map<String, Long>> f : parts) {
                try {
                    f.get().forEach((w, n) -> total.merge(w, n, (a, b) -> a));
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof RuntimeException re) throw re;
                    throw new RuntimeException(e.getCause());
                }
            }
            return total;
        } finally {
            pool.shutdownNow();
        }
    }

    private static Map<String, Long> countSlice(List<String> slice) {
        Map<String, Long> counts = new HashMap<>();
        for (String line : slice) {
            int i = 0, n = line.length();
            while (i < n) {
                while (i < n && !Character.isLetter(line.charAt(i))) i++;
                int start = i;
                while (i < n && Character.isLetter(line.charAt(i))) i++;
                if (i > start) counts.merge(line.substring(start, i).toLowerCase(Locale.ROOT), 1L, Long::sum);
            }
        }
        return counts;
    }
}
