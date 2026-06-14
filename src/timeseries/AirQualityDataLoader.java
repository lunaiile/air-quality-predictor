package timeseries;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads daily PM2.5 air quality records from a CSV file.
 *
 * Expected CSV format (header row required):
 *   date,pm25
 *   2018-01-01,55.3
 *   2018-01-02,61.7
 *   ...
 *
 * The date column is parsed with multiple common formats automatically.
 * Lines that cannot be parsed are skipped with a warning to stderr.
 */
public class AirQualityDataLoader {

    private static final DateTimeFormatter[] FORMATS = {
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
    };

    private final String filePath;

    public AirQualityDataLoader(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Reads the CSV and returns a chronologically ordered list of records.
     *
     * @return list of AirQualityRecord, never null, may be empty
     * @throws IOException if the file cannot be opened
     */
    public List<AirQualityRecord> load() throws IOException {
        List<AirQualityRecord> records = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Skip empty lines
                if (line.isEmpty()) continue;

                // Skip header row (first non-empty line)
                if (firstLine) {
                    firstLine = false;
                    // If the first token cannot be parsed as a date it's a header — skip it
                    String[] parts = line.split(",");
                    if (!isNumeric(parts[parts.length - 1])) continue;
                }

                String[] parts = line.split(",");
                if (parts.length < 2) {
                    System.err.println("Skipping malformed line " + lineNumber + ": " + line);
                    continue;
                }

                // Last numeric column is PM2.5; first column is date
                String dateStr = parts[0].trim();
                String pm25Str = parts[parts.length - 1].trim();

                LocalDate date = parseDate(dateStr);
                if (date == null) {
                    System.err.println("Skipping unreadable date on line " + lineNumber + ": " + dateStr);
                    continue;
                }

                double pm25;
                try {
                    pm25 = Double.parseDouble(pm25Str);
                } catch (NumberFormatException ex) {
                    System.err.println("Skipping non-numeric PM2.5 on line " + lineNumber + ": " + pm25Str);
                    continue;
                }

                if (pm25 < 0) pm25 = 0; // clamp negatives (sensor errors)

                records.add(new AirQualityRecord(date, pm25));
            }
        }

        // Sort chronologically so sliding-window features are always valid
        records.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        return records;
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private LocalDate parseDate(String raw) {
        for (DateTimeFormatter fmt : FORMATS) {
            try {
                return LocalDate.parse(raw, fmt);
            } catch (DateTimeParseException ignored) {}
        }
        return null;
    }

    private boolean isNumeric(String s) {
        try { Double.parseDouble(s); return true; }
        catch (NumberFormatException e) { return false; }
    }
}
