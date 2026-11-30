package businessservice.service;

import businessservice.domain.ChargingSession;
import businessservice.domain.ChargingStation;
import businessservice.domain.Operator;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ChargingBillingService {

    private List<ChargingStation> stations;

    public ChargingBillingService(List<ChargingStation> stations) {
        // optional, but best practice
        this.stations = Collections.unmodifiableList(stations);
    }

    /*

    Stationen bis einschließlich 22 kW laden mit Wechselstrom (AC) und kosten 39 Cent pro kWh, stärkere Stationen (DC) 59
        Cent pro kWh. Der Energiepreis wird auf ganze Cent gerundet (ab 0,5 aufrunden).
    Wer länger als 240 Minuten an der Station steht, zahlt eine Blockiergebühr: 10 Cent pro angefangener Minute danach, höchstens 12 € pro Ladevorgang.
    Der Preis eines Ladevorgangs ist Energiepreis plus Blockiergebühr. Alle Beträge in Cent.

     Ungültige Daten (Ende vor Beginn, negative Energie, Leistung ≤ 0) werden
    schon beim Erzeugen der Datenklassen mit einer IllegalArgumentException abgelehnt.
     */
    public Long revenueCentsForOperator(List<ChargingSession> sessions, Operator operator) {
        // Ladevorgänge, die kürzer als 2 Minuten dauern, werden verworfen: Sie kosten nichts und zählen nicht zur Energie.
        var validStations = sessions.stream().filter(ChargingSession::isLonger).toList();

        // Gibt es eine Station mit der angegebenen Id nicht – als Parameter oder in einem Ladevorgang –, wirft der
        //    Service eine UnknownStationException.
        var stationsNotFound = validStations.stream()
                .map(ChargingSession::stationId)
                .reduce(0,
                        (acc, stationId) -> findStationById(stationId).isPresent() ? acc : acc + 1,
                        (a, b) -> a + b);

//        List.of(1, 2, 3).stream().reduce(0, (accumulated, current) -> accumulated + current);

        if (stationsNotFound > 0) {
            throw new IllegalArgumentException(); // TODO: UnknownStationException
        }

        return 0L;
    }

    private Optional<ChargingStation> findStationById(String id) {
        return stations.stream().filter(s -> s.id().equalsIgnoreCase(id)).findFirst();
    }

    public Long energyWhForStation(List<ChargingSession> sessions, String stationId) {
        throw new UnsupportedOperationException();
    }

}
