package ru.yandex.practicum.sleeptracker;

import java.util.List;
import java.util.function.Function;

public class SleepingSessionCount implements Function<List<SleepingSession>, SleepAnalysisResult> {
    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        int countSessions = sessions.size();
        return new SleepAnalysisResult("Количество сессий сна за переданный период:", countSessions);
    }
}
