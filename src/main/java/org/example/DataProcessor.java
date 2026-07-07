package org.example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public class DataProcessor {
    private final ExecutorService executorService;
    private final Map<String, Integer> resultsMap;
    private final Map<String, Future<Integer>> futureMap;
    private final AtomicInteger taskCounter;
    private final AtomicInteger activeTasksCounter;
    private final Object mapLock = new Object();

    public DataProcessor() {
        this.executorService = Executors.newCachedThreadPool();
        this.resultsMap = new HashMap<>();
        this.futureMap = new HashMap<>();
        this.taskCounter = new AtomicInteger(0);
        this.activeTasksCounter = new AtomicInteger(0);
    }


    public void addTaskToExecute(List<Integer> numbers) {

        String taskName = "task" + taskCounter.incrementAndGet();
        CalculateSumTask task = new CalculateSumTask(numbers, taskName);


        activeTasksCounter.incrementAndGet();

        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
            try {
                Integer result = task.call();

                synchronized (mapLock) {
                    resultsMap.put(taskName, result);
                }

                System.out.println("Задача " + taskName + " завершена. Результат: " + result);
                return result;
            } catch (Exception e) {
                System.err.println("Ошибка при выполнении задачи " + taskName + ": " + e.getMessage());
                throw new RuntimeException(e);
            } finally {
                activeTasksCounter.decrementAndGet();
            }
        }, executorService);


        synchronized (mapLock) {
            futureMap.put(taskName, future);
        }
    }

    public int getActiveTasksCount() {
        return activeTasksCounter.get();
    }


    public Optional<Integer> getResult(String taskName) {
        synchronized (mapLock) {

            if (resultsMap.containsKey(taskName)) {
                return Optional.of(resultsMap.get(taskName));
            }

            Future<Integer> future = futureMap.get(taskName);

            if (future.isDone()) {
                try {
                    Integer result = future.get();
                    resultsMap.put(taskName, result);
                    return Optional.of(result);
                } catch (Exception e) {
                    System.err.println("Ошибка при получении результата: " + e.getMessage());
                    return Optional.empty();
                }
            }


            return Optional.empty();
        }
    }

    public boolean isTaskCompleted(String taskName) {
        synchronized (mapLock) {

            if (resultsMap.containsKey(taskName)) {
                return true;
            }
            Future<Integer> future = futureMap.get(taskName);

            return future.isDone();
        }
    }

    public void shutdown() {
        executorService.shutdown();
    }

}