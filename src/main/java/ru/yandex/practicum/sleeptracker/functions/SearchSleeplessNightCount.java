package ru.yandex.practicum.sleeptracker.functions;

import ru.yandex.practicum.sleeptracker.model.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SearchSleeplessNightCount implements Function<List<SleepingSession>, SleepAnalysisResult> {
    private static final LocalTime NOON = LocalTime.of(12, 0);
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult("Количество бессонных ночей:", 0L);
        }
        SleepingSession first = sessions.get(0);
        SleepingSession last = sessions.get(sessions.size() - 1);
        LocalDate firstNightDate = first.getStart().toLocalTime().isAfter(NOON)
                ? first.getStart().toLocalDate().plusDays(1)
                : first.getStart().toLocalDate().minusDays(1);

        LocalDate lastNightDate = last.getEnd().toLocalDate();

        long totalNights = Period.between(firstNightDate, lastNightDate).getDays();
        if (totalNights <= 0) {
            return new SleepAnalysisResult("Количество бессонных ночей:", 0L);
        }

        Set<LocalDate> nightsWithSleep = Stream.iterate(firstNightDate, date -> date.plusDays(1))
                .limit(totalNights)
                .filter(nightDate -> hasSleepInNight(sessions, nightDate))
                .collect(Collectors.toSet());

        long sleeplessNights = totalNights - nightsWithSleep.size();
        return new SleepAnalysisResult("Количество бессонных ночей:", sleeplessNights);
    }

    private boolean hasSleepInNight(List<SleepingSession> sessions, LocalDate nightDate) {
        LocalDateTime nightStart = nightDate.atStartOfDay();
        LocalDateTime nightEnd = nightDate.atTime(NIGHT_END);

        return sessions.stream()
                .anyMatch(session -> session.getStart().isBefore(nightEnd)
                        && session.getEnd().isAfter(nightStart));
    }
}
