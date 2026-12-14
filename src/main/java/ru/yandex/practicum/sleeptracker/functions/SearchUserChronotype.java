package ru.yandex.practicum.sleeptracker.functions;

import ru.yandex.practicum.sleeptracker.model.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.UserChronotype;

import java.time.LocalTime;
import java.util.List;
import java.util.function.Function;

public class SearchUserChronotype implements Function<List<SleepingSession>, SleepAnalysisResult> {
    private static final LocalTime OWL_SLEEP = LocalTime.of(23, 0);
    private static final LocalTime OWL_WAKE = LocalTime.of(9, 0);
    private static final LocalTime LARK_SLEEP = LocalTime.of(22, 0);
    private static final LocalTime LARK_WAKE = LocalTime.of(7, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult("Хронотип пользователя:", UserChronotype.DOVE);
        }

        List<SleepingSession> nightSessions = sessions.stream()
                .filter(this::isNightSession)
                .toList();

        long owlCount = nightSessions.stream()
                .filter(this::isOwl)
                .count();

        long larkCount = nightSessions.stream()
                .filter(this::isLark)
                .count();

        long doveCount = nightSessions.size() - owlCount - larkCount;

        UserChronotype resultType;
        if (owlCount > larkCount && owlCount > doveCount) {
            resultType = UserChronotype.OWL;
        } else if (larkCount > owlCount && larkCount > doveCount) {
            resultType = UserChronotype.LARK;
        } else {
            resultType = UserChronotype.DOVE;
        }

        return new SleepAnalysisResult("Хронотип пользователя:", resultType);
    }

    private boolean isNightSession(SleepingSession session) {
        LocalTime start = session.getStart().toLocalTime();
        LocalTime end = session.getEnd().toLocalTime();
        boolean crossesMidnight = !session.getStart().toLocalDate().equals(session.getEnd().toLocalDate());
        boolean touchesNight = start.isBefore(LocalTime.of(6, 0)) || end.isBefore(LocalTime.of(6, 0));
        return crossesMidnight || touchesNight;
    }

    private boolean isOwl(SleepingSession session) {
        LocalTime start = session.getStart().toLocalTime();
        LocalTime end = session.getEnd().toLocalTime();
        return start.isAfter(OWL_SLEEP) && end.isAfter(OWL_WAKE);
    }

    private boolean isLark(SleepingSession session) {
        LocalTime start = session.getStart().toLocalTime();
        LocalTime end = session.getEnd().toLocalTime();
        return start.isBefore(LARK_SLEEP) && end.isBefore(LARK_WAKE);
    }
}