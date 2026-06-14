package timeseries;

import java.time.LocalDate;

/**
 * Represents a single day's air quality measurement.
 */
public class AirQualityRecord {

    private final LocalDate date;
    private final double pm25;

    public AirQualityRecord(LocalDate date, double pm25) {
        this.date  = date;
        this.pm25  = pm25;
    }

    public LocalDate getDate()  { return date; }
    public double    getPm25()  { return pm25; }

    @Override
    public String toString() {
        return "AirQualityRecord{date=" + date + ", pm25=" + pm25 + "}";
    }
}
