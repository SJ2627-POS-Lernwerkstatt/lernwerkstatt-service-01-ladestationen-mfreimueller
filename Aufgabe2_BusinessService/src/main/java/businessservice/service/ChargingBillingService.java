package businessservice.service;

import businessservice.domain.ChargingSession;
import businessservice.domain.ChargingStation;
import businessservice.domain.Operator;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static businessservice.foundation.Ensurer.notNull;

public class ChargingBillingService {

    private List<ChargingStation> stations;

    public ChargingBillingService(List<ChargingStation> stations) {
        // optional, but best practice
        this.stations = Collections.unmodifiableList(notNull(stations));
    }

    /*
     Ungültige Daten (Ende vor Beginn, negative Energie, Leistung ≤ 0) werden
    schon beim Erzeugen der Datenklassen mit einer IllegalArgumentException abgelehnt.
     */

    public record SessionStationPair(ChargingSession session, ChargingStation station) {}

    public Long revenueCentsForOperator(List<ChargingSession> sessions/*, Operator operator -- this is actually crap, why is it here or needed? - mf*/) {
        notNull(sessions);

        // Ladevorgänge, die kürzer als 2 Minuten dauern, werden verworfen: Sie kosten nichts und zählen nicht zur Energie.
//        var validStations = sessions.stream().filter(ChargingSession::isLonger).toList();

        // Gibt es eine Station mit der angegebenen Id nicht – als Parameter oder in einem Ladevorgang –, wirft der
        //    Service eine UnknownStationException.
//        var stationsNotFound = validStations.stream()
//                .map(ChargingSession::stationId)
//                .reduce(0,
//                        (acc, stationId) -> findStationById(stationId).isPresent() ? acc : acc + 1,
//                        (a, b) -> a + b);

//        List.of(1, 2, 3).stream().reduce(0, (accumulated, current) -> accumulated + current);

//        if (stationsNotFound > 0) {
//            throw new IllegalArgumentException(); // TODO: UnknownStationException
//        }

        return sessions.stream()
                .filter(ChargingSession::isLonger)
                .map(s -> new SessionStationPair(s, findStationById(s.stationId()).orElseThrow(() -> new IllegalArgumentException())))
                .map(s -> s.session.calculateCostsForStation(s.station))
                .reduce(0L, Long::sum);
    }

    private Optional<ChargingStation> findStationById(String id) {
        return stations.stream().filter(s -> s.id().equalsIgnoreCase(id)).findFirst();
    }

    public Long energyWhForStation(List<ChargingSession> sessions, String stationId) {
        // TODO: this method is probably too much for the actual exam
        throw new UnsupportedOperationException();
    }

}
