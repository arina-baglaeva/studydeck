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
                    )),
            new StarterDeck("it-english", "IT English: базовые слова",
                    "Английские слова, которые часто встречаются в работе программиста.",
                    List.of(
                            new ParsedCard("bug", "ошибка в программе"),
                            new ParsedCard("feature", "новая возможность или функция продукта"),
                            new ParsedCard("deploy", "развернуть приложение на сервере"),
                            new ParsedCard("release", "выпуск новой версии"),
                            new ParsedCard("branch", "ветка в системе контроля версий"),
                            new ParsedCard("merge", "слить изменения из одной ветки в другую"),
                            new ParsedCard("commit", "зафиксировать изменения в репозитории"),
                            new ParsedCard("pull request", "запрос на слияние изменений"),
                            new ParsedCard("issue", "задача или сообщение о проблеме"),
                            new ParsedCard("refactor", "переписать код без изменения поведения"),
                            new ParsedCard("legacy code", "старый код, который сложно поддерживать"),
                            new ParsedCard("deadline", "крайний срок сдачи работы"),
                            new ParsedCard("review", "проверка кода или изменений коллегой"),
                            new ParsedCard("rollback", "откатить изменения к предыдущей версии")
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
