package com.studydeck.service;

import com.studydeck.dto.ParsedCard;

import java.util.List;
import java.util.Optional;

public final class StarterDeckCatalog {

    private static final List<StarterDeck> DECKS = List.of(
            new StarterDeck("java", "Java: основные термины",
                    "Базовые понятия языка Java и среды выполнения.",
                    List.of(
                            new ParsedCard("JVM", "Виртуальная машина Java, которая исполняет байт-код."),
                            new ParsedCard("JDK", "Комплект для разработки на Java. Включает компилятор javac и среду выполнения."),
                            new ParsedCard("JRE", "Среда выполнения Java-программ, включающая JVM и библиотеки."),
                            new ParsedCard("Байт-код", "Инструкции для JVM, которые компилятор Java записывает в файлы .class."),
                            new ParsedCard("Класс", "Тип, который описывает поля и методы объектов."),
                            new ParsedCard("Объект", "Экземпляр класса со своим состоянием."),
                            new ParsedCard("Конструктор", "Объявление в классе, которое задаёт, как инициализировать новый объект."),
                            new ParsedCard("Интерфейс", "Тип, который задаёт контракт для реализующих его классов."),
                            new ParsedCard("Пакет", "Именованная группа связанных типов Java."),
                            new ParsedCard("Примитивный тип", "Тип, переменные которого хранят значения напрямую. Примеры — int и boolean."),
                            new ParsedCard("Исключение", "Объект, который сигнализирует о нарушении нормального хода выполнения программы."),
                            new ParsedCard("Сборщик мусора", "Механизм JVM, который освобождает память от объектов, недоступных программе.")
                    ))
    );

    private StarterDeckCatalog() {
    }

    public static List<StarterDeck> all() {
        return DECKS;
    }

    public static Optional<StarterDeck> findById(String id) {
        return DECKS.stream().filter(deck -> deck.id().equals(id)).findFirst();
    }
}
