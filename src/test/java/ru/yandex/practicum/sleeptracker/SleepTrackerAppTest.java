package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.functions.*;
import ru.yandex.practicum.sleeptracker.model.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.UserChronotype;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SleepTrackerAppTest {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private static final LocalDateTime localDateTimeStart1 = LocalDateTime.parse("01.10.25 23:15", formatter);
    private static final LocalDateTime localDateTimeEnd1 = LocalDateTime.parse("02.10.25 07:30", formatter);

    private static final LocalDateTime localDateTimeStart2 = LocalDateTime.parse("02.10.25 23:50", formatter);
    private static final LocalDateTime localDateTimeEnd2 = LocalDateTime.parse("03.10.25 06:40", formatter);

    private static final LocalDateTime localDateTimeStart3 = LocalDateTime.parse("03.10.25 23:50", formatter);
    private static final LocalDateTime localDateTimeEnd3 = LocalDateTime.parse("04.10.25 06:40", formatter);

    @Test
    void shouldReturnSessionsSize2() {
        List<SleepingSession> sleepingSessions = List.of(
                new SleepingSession(localDateTimeStart1, localDateTimeEnd1, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart2, localDateTimeEnd2, SleepQuality.NORMAL));

        SearchSessionCount searchSessionCount = new SearchSessionCount();
        SleepAnalysisResult sleepAnalysisResult = searchSessionCount.apply(sleepingSessions);
        assertEquals(2, sleepAnalysisResult.getValue(), "Количество сессий сна не сходится");
        assertEquals("Количество сессий сна за переданный период:", sleepAnalysisResult.getDescription(),
                "Описания не сходится");
    }

    @Test
    void shouldReturn0WhenEmpty() {
        List<SleepingSession> sleepingSessions = new ArrayList<>();
        SearchSessionCount searchSessionCount = new SearchSessionCount();
        SleepAnalysisResult sleepAnalysisResult = searchSessionCount.apply(sleepingSessions);
        assertEquals(0, sleepAnalysisResult.getValue(), "Количество сессий не равно нулю");
    }

    @Test
    void shouldReturnMinDuration() {
        List<SleepingSession> sleepingSessions = List.of(
                new SleepingSession(localDateTimeStart1, localDateTimeEnd1, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart2, localDateTimeEnd2, SleepQuality.NORMAL));

        SearchMinimum searchMinimum = new SearchMinimum();
        SleepAnalysisResult sleepAnalysisResult = searchMinimum.apply(sleepingSessions);
        assertEquals(410L, sleepAnalysisResult.getValue(), "Неверный вывод минимума");
        assertEquals("Минимальная продолжительность сессии (в минутах):", sleepAnalysisResult.getDescription(),
                "Описания не сходятся");
    }

    @Test
    void shouldReturnZeroNotMin() {
        List<SleepingSession> sleepingSessions = new ArrayList<>();
        SearchMinimum searchMinimum = new SearchMinimum();
        SleepAnalysisResult sleepAnalysisResult = searchMinimum.apply(sleepingSessions);
        assertEquals(0L, sleepAnalysisResult.getValue(), "Минимум должен равняться нулю");
    }

    @Test
    void shouldReturnMaxDuration() {
        List<SleepingSession> sleepingSessions = List.of(
                new SleepingSession(localDateTimeStart1, localDateTimeEnd1, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart2, localDateTimeEnd2, SleepQuality.NORMAL));

        SearchMaximum searchMaximum = new SearchMaximum();
        SleepAnalysisResult sleepAnalysisResult = searchMaximum.apply(sleepingSessions);
        assertEquals(495L, sleepAnalysisResult.getValue(), "Неверный вывод максимума");
        assertEquals("Максимальная продолжительность сессии (в минутах):", sleepAnalysisResult.getDescription(),
                "Описания не сходятся");
    }

    @Test
    void shouldReturnZeroNotMax() {
        List<SleepingSession> sleepingSessions = new ArrayList<>();
        SearchMaximum searchMaximum = new SearchMaximum();
        SleepAnalysisResult sleepAnalysisResult = searchMaximum.apply(sleepingSessions);
        assertEquals(0L, sleepAnalysisResult.getValue(), "Максимум должен равняться нулю");
    }

    @Test
    void shouldReturnAverageDuration() {
        List<SleepingSession> sleepingSessions = List.of(
                new SleepingSession(localDateTimeStart1, localDateTimeEnd1, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart2, localDateTimeEnd2, SleepQuality.NORMAL));

        SearchAverage searchAverage = new SearchAverage();
        SleepAnalysisResult sleepAnalysisResult = searchAverage.apply(sleepingSessions);
        assertEquals(452.5, sleepAnalysisResult.getValue(), "Неверный вывод среднего значения");
        assertEquals("Средняя продолжительность сессии (в минутах):", sleepAnalysisResult.getDescription(),
                "Описания не сходятся");
    }

    @Test
    void shouldReturnZeroNotAverage() {
        List<SleepingSession> sleepingSessions = new ArrayList<>();
        SearchAverage searchAverage = new SearchAverage();
        SleepAnalysisResult sleepAnalysisResult = searchAverage.apply(sleepingSessions);
        assertEquals(0.0, sleepAnalysisResult.getValue(), "Среднее должно равняться нулю");
    }

    @Test
    void shouldReturnSleeplessNights() {
        List<SleepingSession> sleepingSessions = List.of(
                new SleepingSession(localDateTimeStart1, localDateTimeEnd1, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart3, localDateTimeEnd3, SleepQuality.NORMAL));

        SearchSleeplessNightCount searchSleeplessNightCount = new SearchSleeplessNightCount();
        SleepAnalysisResult sleepAnalysisResult = searchSleeplessNightCount.apply(sleepingSessions);
        assertEquals(1L, sleepAnalysisResult.getValue(), "Должна быть 1 бессонная ночь");
        assertEquals("Количество бессонных ночей:", sleepAnalysisResult.getDescription(), "Описания не сходится");
    }

    @Test
    void shouldNotCountNightWithSleepAsSleepless() {
        LocalDateTime start1 = LocalDateTime.parse("01.10.25 23:45", formatter);
        LocalDateTime end1 = LocalDateTime.parse("02.10.25 05:30", formatter);
        LocalDateTime start2 = LocalDateTime.parse("02.10.25 23:30", formatter);
        LocalDateTime end2 = LocalDateTime.parse("03.10.25 07:00", formatter);

        List<SleepingSession> sessions = List.of(
                new SleepingSession(start1, end1, SleepQuality.GOOD),
                new SleepingSession(start2, end2, SleepQuality.GOOD)
        );

        SearchSleeplessNightCount searchSleeplessNightCount = new SearchSleeplessNightCount();
        SleepAnalysisResult sleepAnalysisResult = searchSleeplessNightCount.apply(sessions);

        assertEquals(0L, sleepAnalysisResult.getValue(), "Ночи со сном не должны считаться бессонными");
    }

    @Test
    void shouldHandleFirstSessionBeforeNoonAndMonthBoundary() {
        LocalDateTime start1 = LocalDateTime.parse("31.10.25 09:00", formatter);
        LocalDateTime end1 = LocalDateTime.parse("31.10.25 11:00", formatter);
        LocalDateTime start2 = LocalDateTime.parse("31.10.25 23:30", formatter);
        LocalDateTime end2 = LocalDateTime.parse("01.11.25 07:00", formatter);

        List<SleepingSession> sessions = List.of(
                new SleepingSession(start1, end1, SleepQuality.BAD),
                new SleepingSession(start2, end2, SleepQuality.GOOD)
        );

        SearchSleeplessNightCount searchSleeplessNightCount = new SearchSleeplessNightCount();
        SleepAnalysisResult sleepAnalysisResult = searchSleeplessNightCount.apply(sessions);

        assertEquals(2L, sleepAnalysisResult.getValue(), "Неверный подсчёт при сдвиге до 12:00 и смене месяца");
    }

    @Test
    void shouldReturnZeroSleeplessNightsWhenEmpty() {
        List<SleepingSession> sessions = new ArrayList<>();

        SearchSleeplessNightCount searchSleeplessNightCount = new SearchSleeplessNightCount();
        SleepAnalysisResult sleepAnalysisResult = searchSleeplessNightCount.apply(sessions);

        assertEquals(0L, sleepAnalysisResult.getValue(), "Для пустого списка должно быть 0 бессонных ночей");
    }

    @Test
    void shouldReturnCorrectBadSessionsResult() {
        List<SleepingSession> sleepingSessions = List.of(
                new SleepingSession(localDateTimeStart1, localDateTimeEnd1, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart2, localDateTimeEnd2, SleepQuality.BAD),
                new SleepingSession(localDateTimeStart3, localDateTimeEnd3, SleepQuality.NORMAL));

        SearchBadResults searchBadResults = new SearchBadResults();
        SleepAnalysisResult sleepAnalysisResult = searchBadResults.apply(sleepingSessions);

        assertEquals(1L, sleepAnalysisResult.getValue(), "Количество плохих сессий сна должно быть равно единице");
    }

    @Test
    void shouldReturnZeroBadSessionsResult() {
        List<SleepingSession> sleepingSessions = List.of(
                new SleepingSession(localDateTimeStart1, localDateTimeEnd1, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart2, localDateTimeEnd2, SleepQuality.GOOD),
                new SleepingSession(localDateTimeStart3, localDateTimeEnd3, SleepQuality.GOOD));

        SearchBadResults searchBadResults = new SearchBadResults();
        SleepAnalysisResult sleepAnalysisResult = searchBadResults.apply(sleepingSessions);

        assertEquals(0L, sleepAnalysisResult.getValue(), "Количество плохих сессий сна должно быть равно нулю");
    }

    @Test
    void shouldReturnOwlUserChronotype() {
        LocalDateTime start1 = LocalDateTime.parse("01.10.25 23:30", formatter);
        LocalDateTime end1 = LocalDateTime.parse("02.10.25 10:00", formatter);
        LocalDateTime start2 = LocalDateTime.parse("02.10.25 23:45", formatter);
        LocalDateTime end2 = LocalDateTime.parse("03.10.25 09:30", formatter);

        List<SleepingSession> sessions = List.of(
                new SleepingSession(start1, end1, SleepQuality.GOOD),
                new SleepingSession(start2, end2, SleepQuality.NORMAL)
        );

        SearchUserChronotype searchUserChronotype = new SearchUserChronotype();
        SleepAnalysisResult result = searchUserChronotype.apply(sessions);

        assertEquals(UserChronotype.OWL, result.getValue(), "Должен определиться хронотип 'OWL'");
    }

    @Test
    void shouldReturnDoveWhenCountsEquals() {
        LocalDateTime owlStart = LocalDateTime.parse("01.10.25 23:30", formatter);
        LocalDateTime owlEnd = LocalDateTime.parse("02.10.25 10:00", formatter);

        LocalDateTime larkStart = LocalDateTime.parse("02.10.25 21:00", formatter);
        LocalDateTime larkEnd = LocalDateTime.parse("03.10.25 06:00", formatter);

        List<SleepingSession> sessions = List.of(
                new SleepingSession(owlStart, owlEnd, SleepQuality.GOOD),
                new SleepingSession(larkStart, larkEnd, SleepQuality.GOOD)
        );

        SearchUserChronotype searchUserChronotype = new SearchUserChronotype();
        SleepAnalysisResult result = searchUserChronotype.apply(sessions);

        assertEquals(UserChronotype.DOVE, result.getValue(), "При равном количестве ночей должен вернуться 'DOVE'");
    }
}
