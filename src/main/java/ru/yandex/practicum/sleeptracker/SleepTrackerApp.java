package ru.yandex.practicum.sleeptracker;

import ru.yandex.practicum.sleeptracker.functions.*;
import ru.yandex.practicum.sleeptracker.io.SleepLogReader;
import ru.yandex.practicum.sleeptracker.model.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

public class SleepTrackerApp {

    private static final List<Function<List<SleepingSession>, SleepAnalysisResult>> FUNCTIONS = List.of(
            new SearchSessionCount(),
            new SearchSleeplessNightCount(),
            new SearchMinimum(),
            new SearchMaximum(),
            new SearchAverage(),
            new SearchBadResults(),
        new SearchUserChronotype()
    );

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Укажите путь к файлу лога в аргументах командной строки.");
            return;
        }
        SleepLogReader sleepLogReader = new SleepLogReader();
        List<SleepingSession> sessions;

        try {
            sessions = sleepLogReader.loadSessions(args[0]);
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла лога: " + e.getMessage());
            return;
        }

        FUNCTIONS.stream()
                .map(function -> function.apply(sessions))
                .forEach(System.out::println);
    }
}