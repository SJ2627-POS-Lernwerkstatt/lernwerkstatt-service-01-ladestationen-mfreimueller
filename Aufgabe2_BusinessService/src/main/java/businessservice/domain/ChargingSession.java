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

    public long calculateCostsForStation(ChargingStation station) {
        notNull(station);

        return station.pricePerHour() * duration() + costPerHours();
    }

    // private, because this info isn't necessary for outside callers
    private int costPerHours() {
        var duration = duration();
        if (duration < 240) {
            return 0;
        } else {
//        Wer länger als 240 Minuten an der Station steht, zahlt eine Blockiergebühr: 10 Cent pro angefangener Minute danach, höchstens 12 € pro Ladevorgang.
//        Der Preis eines Ladevorgangs ist Energiepreis plus Blockiergebühr. Alle Beträge in Cent.
            var remainingMinutes = (int)(240 - duration);
            return Math.min(120, remainingMinutes * 10);
        }
    }

}
