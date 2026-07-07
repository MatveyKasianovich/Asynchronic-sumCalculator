package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        DataProcessor processor = new DataProcessor();

        try {

            List<List<Integer>> testData = Arrays.asList(
                    Arrays.asList(1, 2, 3, 4, 5),
                    Arrays.asList(10, 20, 30, 40, 50),
                    Arrays.asList(100, 200, 300, 400, 500)
            );


            System.out.println("Добавление задач");
            for (List<Integer> data : testData) {
                processor.addTaskToExecute(data);
                System.out.println("Активных задач: " + processor.getActiveTasksCount());
            }


            System.out.println("\nПроверка результатов");
            Thread.sleep(300);

            for (int i = 1; i <= testData.size(); i++) {
                String taskName = "task" + i;
                Optional<Integer> result = processor.getResult(taskName);
                System.out.println(taskName + ": " +
                        (result.isPresent() ? result.get() : "еще выполняется"));
            }

        } finally {
            processor.shutdown();
            System.out.println("\nПриложение завершено.");
        }
    }
}