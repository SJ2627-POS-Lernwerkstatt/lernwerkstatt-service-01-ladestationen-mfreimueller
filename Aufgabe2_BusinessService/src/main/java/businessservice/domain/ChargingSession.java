package businessservice.domain;

import java.time.Duration;
import java.time.LocalDateTime;

public record ChargingSession(String stationId, String vehicle, LocalDateTime start, LocalDateTime end, Integer energyWh) {

    public long duration() {
        return Duration.between(end, start).toMinutes();
    }

    public boolean isLonger() {
        return duration() >= 2;
    }

}
