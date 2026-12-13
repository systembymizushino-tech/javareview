package javareview.p10;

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

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            int totalLines = lines.size();
            int chunkSize = (totalLines + threads - 1) / threads;
            if (chunkSize < 1) {
                chunkSize = 1;
            }

            java.util.List<Callable<Map<String, Long>>> tasks = new java.util.ArrayList<>();
            for (int i = 0; i < totalLines; i += chunkSize) {
                int end = Math.min(totalLines, i + chunkSize);
                List<String> subList = lines.subList(i, end);
                tasks.add(() -> {
                    Map<String, Long> localCounts = new HashMap<>();
                    for (String line : subList) {
                        if (line == null) {
                            continue;
                        }
                        int len = line.length();
                        int idx = 0;
                        while (idx < len) {
                            while (idx < len && !Character.isLetter(line.charAt(idx))) {
                                idx++;
                            }
                            if (idx >= len) {
                                break;
                            }
                            int start = idx;
                            while (idx < len && Character.isLetter(line.charAt(idx))) {
                                idx++;
                            }
                            String word = line.substring(start, idx).toLowerCase(Locale.ROOT);
                            localCounts.put(word, localCounts.getOrDefault(word, 0L) + 1);
                        }
                    }
                    return localCounts;
                });
            }

            List<Future<Map<String, Long>>> futures = executor.invokeAll(tasks);
            Map<String, Long> result = new HashMap<>();

            for (Future<Map<String, Long>> future : futures) {
                try {
                    Map<String, Long> subMap = future.get();
                    for (Map.Entry<String, Long> entry : subMap.entrySet()) {
                        result.put(
                            entry.getKey(),
                            result.getOrDefault(entry.getKey(), 0L) + entry.getValue()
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

            return result;

        } finally {
            executor.shutdown();
        }
    }
}
