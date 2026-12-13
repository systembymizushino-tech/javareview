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

        int totalLines = lines.size();
        int actualThreads = Math.min(threads, totalLines);

        ExecutorService executor = Executors.newFixedThreadPool(actualThreads);
        List<Callable<Map<String, Long>>> tasks = new ArrayList<>(actualThreads);

        int chunkSize = (totalLines + actualThreads - 1) / actualThreads;

        for (int i = 0; i < actualThreads; i++) {
            int start = i * chunkSize;
            if (start >= totalLines) {
                break;
            }
            int end = Math.min(start + chunkSize, totalLines);
            List<String> chunk = lines.subList(start, end);

            tasks.add(() -> {
                Map<String, Long> localCounts = new HashMap<>();
                for (String line : chunk) {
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
                        // Find end of word
                        int startIdx = idx;
                        while (idx < length && Character.isLetter(line.charAt(idx))) {
                            idx++;
                        }
                        String word = line.substring(startIdx, idx).toLowerCase(Locale.ROOT);
                        localCounts.put(word, localCounts.getOrDefault(word, 0L) + 1);
                    }
                }
                return localCounts;
            });
        }

        try {
            List<Future<Map<String, Long>>> futures = executor.invokeAll(tasks);
            Map<String, Long> finalResult = new HashMap<>();

            for (Future<Map<String, Long>> future : futures) {
                Map<String, Long> partial = future.get();
                for (Map.Entry<String, Long> entry : partial.entrySet()) {
                    finalResult.merge(entry.getKey(), entry.getValue(), Long::sum);
                }
            }
            return finalResult;
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            } else {
                throw new RuntimeException(cause);
            }
        } finally {
            executor.shutdown();
        }
    }
}
