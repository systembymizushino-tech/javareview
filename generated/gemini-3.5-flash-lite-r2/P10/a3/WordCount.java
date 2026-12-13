package javareview.p10;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class WordCount {

    public static Map<String, Long> count(List<String> lines, int threads) throws InterruptedException {
        if (threads < 1) {
            throw new IllegalArgumentException("Threads must be at least 1");
        }
        if (lines == null || lines.isEmpty()) {
            return new HashMap<>();
        }

        int numThreads = Math.min(threads, lines.size());
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        try {
            List<Callable<Map<String, Long>>> tasks = new ArrayList<>();
            int totalLines = lines.size();
            for (int i = 0; i < numThreads; i++) {
                int start = (i * totalLines) / numThreads;
                int end = ((i + 1) * totalLines) / numThreads;
                List<String> subList = lines.subList(start, end);
                tasks.add(() -> {
                    Map<String, Long> localCounts = new HashMap<>();
                    for (String line : subList) {
                        if (line == null) {
                            continue;
                        }
                        int length = line.length();
                        int idx = 0;
                        while (idx < length) {
                            // Find start of word
                            while (idx < length && !Character.isLetter(line.charAt(idx))) {
                                idx++;
                            }
                            if (idx >= length) {
                                break;
                            }
                            int startIdx = idx;
                            // Find end of word
                            while (idx < length && Character.isLetter(line.charAt(idx))) {
                                idx++;
                            }
                            String word = line.substring(startIdx, idx).toLowerCase(Locale.ROOT);
                            localCounts.put(word, localCounts.getOrDefault(word, 0L) + 1L);
                        }
                    }
                    return localCounts;
                });
            }

            List<Future<Map<String, Long>>> futures = executor.invokeAll(tasks);
            Map<String, Long> finalCounts = new HashMap<>();

            for (Future<Map<String, Long>> future : futures) {
                try {
                    Map<String, Long> localCounts = future.get();
                    for (Map.Entry<String, Long> entry : localCounts.entrySet()) {
                        finalCounts.put(
                            entry.getKey(),
                            finalCounts.getOrDefault(entry.getKey(), 0L) + entry.getValue()
                        );
                    }
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof RuntimeException) {
                        throw (RuntimeException) cause;
                    } else if (cause instanceof Error) {
                        throw (Error) cause;
                    } else {
                        throw new RuntimeException(cause);
                    }
                }
            }

            return finalCounts;
        } finally {
            executor.shutdown();
        }
    }
}
