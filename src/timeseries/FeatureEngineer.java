package timeseries;

import weka.core.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts a list of AirQualityRecord into a Weka Instances dataset
 * ready for training or prediction.
 *
 * Features produced (10 total):
 *  0  today_pm25       – current day value (used at predict time)
 *  1  lag1             – previous day PM2.5
 *  2  lag2             – 2 days ago
 *  3  lag6             – 6 days ago
 *  4  ma7              – 7-day moving average
 *  5  ma30             – 30-day moving average
 *  6  std7             – 7-day rolling standard deviation
 *  7  high_days_7      – count of days in last 7 with PM2.5 > 75
 *  8  month            – calendar month (1-12)
 *  9  season           – 0=spring 1=summer 2=autumn 3=winter
 * 10  pm25_next (class)– next day's PM2.5 (target)
 *
 * Minimum 35 records required (to have enough history for ma30).
 */
public class FeatureEngineer {

    private final List<AirQualityRecord> records;

    public FeatureEngineer(List<AirQualityRecord> records) {
        this.records = records;
    }

    /**
     * Build and return a fully attributed Weka Instances object.
     * The class attribute is the last attribute (pm25_next).
     */
    public Instances buildFeatures() {
        ArrayList<Attribute> attrs = new ArrayList<>();
        attrs.add(new Attribute("today_pm25"));
        attrs.add(new Attribute("lag1"));
        attrs.add(new Attribute("lag2"));
        attrs.add(new Attribute("lag6"));
        attrs.add(new Attribute("ma7"));
        attrs.add(new Attribute("ma30"));
        attrs.add(new Attribute("std7"));
        attrs.add(new Attribute("high_days_7"));
        attrs.add(new Attribute("month"));
        attrs.add(new Attribute("season"));
        attrs.add(new Attribute("pm25_next")); // class

        Instances dataset = new Instances("AirQuality", attrs, records.size());
        dataset.setClassIndex(attrs.size() - 1);

        int start = 30; // need 30 days of history minimum
        for (int i = start; i < records.size() - 1; i++) {
            double[] vals = computeFeatures(i);
            double   next = records.get(i + 1).getPm25();

            double[] row = new double[attrs.size()];
            System.arraycopy(vals, 0, row, 0, vals.length);
            row[vals.length] = next;

            dataset.add(new DenseInstance(1.0, row));
        }

        return dataset;
    }

    /**
     * Compute the 10 feature values for a given index.
     * Used both during training (buildFeatures) and prediction (MainWindow).
     */
    public double[] computeFeatures(int i) {
        double today = records.get(i).getPm25();

        double lag1 = records.get(i - 1).getPm25();
        double lag2 = records.get(i - 2).getPm25();
        double lag6 = records.get(i - 6).getPm25();

        // 7-day moving average (today + 6 prior)
        double sum7 = today;
        for (int j = i - 6; j < i; j++) sum7 += records.get(j).getPm25();
        double ma7 = sum7 / 7.0;

        // 30-day moving average (today + 29 prior)
        double sum30 = today;
        for (int j = i - 29; j < i; j++) sum30 += records.get(j).getPm25();
        double ma30 = sum30 / 30.0;

        // 7-day rolling std dev
        double var = Math.pow(today - ma7, 2);
        for (int j = i - 6; j < i; j++) var += Math.pow(records.get(j).getPm25() - ma7, 2);
        double std7 = Math.sqrt(var / 7.0);

        // high-pollution day count in last 7
        int highDays = today > 75 ? 1 : 0;
        for (int j = i - 6; j < i; j++) if (records.get(j).getPm25() > 75) highDays++;

        int month  = records.get(i).getDate().getMonthValue();
        int season = getSeason(month);

        return new double[]{today, lag1, lag2, lag6, ma7, ma30, std7, highDays, month, season};
    }

    private int getSeason(int m) {
        if (m >= 3 && m <= 5)  return 0; // spring
        if (m >= 6 && m <= 8)  return 1; // summer
        if (m >= 9 && m <= 11) return 2; // autumn
        return 3;                          // winter
    }
}
