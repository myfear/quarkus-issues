package quarkus.issues.report;

import quarkus.issues.model.Issue;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Compute age_days and mttr_days from created_at / closed_at. */
public class TimeSeriesHelper {

    private static final List<DateTimeFormatter> PARSERS = List.of(
            DateTimeFormatter.ISO_DATE_TIME,
            DateTimeFormatter.ISO_INSTANT,
            DateTimeFormatter.ISO_OFFSET_DATE_TIME
    );

    public static void computeAndSet(List<Issue> issues) {
        ZonedDateTime now = ZonedDateTime.now();
        for (Issue issue : issues) {
            Instant created = parseInstant(issue.getCreated_at());
            if (created != null) {
                long days = ChronoUnit.DAYS.between(created.atZone(now.getZone()), now);
                issue.setAge_days((int) Math.max(0, days));
            }
            if ("closed".equalsIgnoreCase(issue.getState())) {
                Instant closed = parseInstant(issue.getClosed_at());
                if (created != null && closed != null && !closed.isBefore(created)) {
                    long mttr = ChronoUnit.DAYS.between(created, closed);
                    issue.setMttr_days((int) Math.max(0, mttr));
                }
            }
        }
    }

    private static Instant parseInstant(String s) {
        if (s == null || s.isBlank()) return null;
        for (DateTimeFormatter f : PARSERS) {
            try {
                return Instant.from(f.parse(s));
            } catch (Exception ignored) {}
        }
        try {
            return Instant.parse(s);
        } catch (Exception ignored) {}
        return null;
    }
}
