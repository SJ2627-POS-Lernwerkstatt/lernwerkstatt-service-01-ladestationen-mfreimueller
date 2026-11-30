package businessservice.domain;

import java.time.Duration;
import java.time.LocalDateTime;

import static businessservice.foundation.Ensurer.*;

public record ChargingSession(String stationId, String vehicle, LocalDateTime start, LocalDateTime end, Integer energyWh) {

    public ChargingSession {
        notEmptyOrWhitespace(notNull(stationId));
        notEmptyOrWhitespace(notNull(vehicle));
        dateBeforeDate(notNull(start), notNull(end));
        positiveOrZero(notNull(energyWh));
    }

    public long duration() {
        return Duration.between(end, start).toMinutes();
    }

    public boolean isLonger() {
        return duration() >= 2;
    }

}
