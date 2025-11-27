package com.example.docapp;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class Main {
    public static void main(String[] args) throws Exception {
        Path reviewsFile = Path.of("data", "reviews.txt");
        List<String> reviews;
        if (Files.exists(reviewsFile)) {
            reviews = Files.readAllLines(reviewsFile);
        } else {
            reviews = List.of(
                "UI приятный, но не хватает ночного режима",
                "Экспорт PDF иногда ломает форматирование",
                "Документация понятна, молодцы"
            );
        }

        Map<String, Long> sentimentStats = reviews.stream()
            .map(String::toLowerCase)
            .collect(
                LinkedHashMap::new,
                (map, review) -> {
                    String sentiment = classify(review);
                    map.put(sentiment, map.getOrDefault(sentiment, 0L) + 1);
                },
                LinkedHashMap::putAll
            );

        System.out.println("Распределение отзывов по тону: " + sentimentStats);
        System.out.println("Рекомендуемые действия: ");
        sentimentStats.forEach((sentiment, count) -> {
            switch (sentiment) {
                case "negative" -> System.out.println(" - Пересмотреть проблемные сценарии (" + count + ")");
                case "neutral" -> System.out.println(" - Связаться с пользователями для уточнений (" + count + ")");
                case "positive" -> System.out.println(" - Зафиксировать успешные находки (" + count + ")");
                default -> System.out.println(" - Неизвестная категория: " + sentiment);
            }
        });
    }

    private static String classify(String review) {
        String normalized = review.toLowerCase();
        if (normalized.contains("не хватает") || normalized.contains("ломает") || normalized.contains("плохо")) {
            return "negative";
        }
        if (normalized.contains("понятна") || normalized.contains("молодцы") || normalized.contains("класс")) {
            return "positive";
        }
        return "neutral";
    }
}
