package businessservice.domain;

public record ChargingStation(String id, Operator operator, Integer powerKw) {

    public int pricePerHour() {
        if (powerKw == 22) {
            return 39;
        } else {
            return 59;
        }
    }

}
