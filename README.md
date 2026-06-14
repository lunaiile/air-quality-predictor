# Air Quality Predictor — Algiers 🌍

A desktop Java application that predicts **tomorrow's PM2.5 air quality** for Algiers, Algeria using machine learning (Weka M5P model tree). Built as a university time-series analysis project.

![Java](https://img.shields.io/badge/Java-17+-blue?style=flat-square&logo=java)
![Weka](https://img.shields.io/badge/Weka-3.8-orange?style=flat-square)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-lightgrey?style=flat-square)

---

## Features

- **AI prediction** — M5P model tree trained on historical PM2.5 data, predicts next day's value
- **Intuitive input** — select how the air feels today (Fresh / Clean / Hazy / Heavy / Thick) as the current-day signal
- **Live clock** — real-time date and time displayed in the header
- **Historical stats** — shows average, worst, and best recorded PM2.5 from your dataset
- **AQI result card** — color-coded prediction with health advice and affected groups
- **Professional UI** — custom-painted Swing components, no emojis, no third-party UI libraries

---

## Project Structure

```
airquality/
├── src/
│   └── timeseries/
│       ├── Main.java                 # Entry point
│       ├── MainWindow.java           # Full UI (Swing)
│       ├── AirQualityRecord.java     # Data model (date + PM2.5)
│       ├── AirQualityDataLoader.java # CSV parser
│       ├── FeatureEngineer.java      # Feature extraction for ML
│       └── WekaModel.java            # Weka classifier wrapper
├── data/
│   └── algiers_sample.csv            # Sample dataset (replace with your own)
├── lib/
│   └── weka.jar                      # Weka library (add manually — see Setup)
└── README.md
```

---

## Setup

### Requirements
- Java 17 or higher
- [Weka 3.8](https://waikato.github.io/weka-wiki/downloading_weka/) — download `weka.jar`

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/air-quality-predictor.git
   cd air-quality-predictor
   ```

2. **Add Weka**
   - Download `weka.jar` from [https://waikato.github.io/weka-wiki/downloading_weka/](https://waikato.github.io/weka-wiki/downloading_weka/)
   - Place it in the `lib/` folder

3. **Compile**
   ```bash
   mkdir -p out
   javac -cp lib/weka.jar -d out src/timeseries/*.java
   ```

4. **Run**
   ```bash
   java -cp out:lib/weka.jar timeseries.Main
   ```
   On Windows use `;` instead of `:` in the classpath:
   ```bash
   java -cp out;lib/weka.jar timeseries.Main
   ```

### Using your own data

Place your CSV file in the `data/` folder (or anywhere accessible) and name it `algiers.csv` in the same directory as the JAR, or select it via the file chooser when the app opens.

**CSV format:**
```
date,pm25
2021-01-01,63.4
2021-01-02,71.2
...
```
- Date formats accepted: `yyyy-MM-dd`, `dd/MM/yyyy`, `MM/dd/yyyy`
- Minimum ~35 rows required for training features (30-day window)
- More data = better predictions (2000+ days recommended)

---

## How It Works

### Feature Engineering
The model uses 10 features computed from the historical data:

| Feature | Description |
|---|---|
| `today_pm25` | Current day's PM2.5 (from user selection) |
| `lag1`, `lag2`, `lag6` | Previous day values (1, 2, 6 days ago) |
| `ma7` | 7-day moving average |
| `ma30` | 30-day moving average |
| `std7` | 7-day rolling standard deviation |
| `high_days_7` | Days in last 7 where PM2.5 > 75 |
| `month` | Calendar month (1–12) |
| `season` | 0=Spring, 1=Summer, 2=Autumn, 3=Winter |

### Model
- **Algorithm:** M5P Model Tree (Weka implementation)
- **Target:** Next day's PM2.5 concentration (µg/m³)
- **Training:** All available historical records after feature computation

### AQI Thresholds

| PM2.5 (µg/m³) | Level | Color |
|---|---|---|
| ≤ 35 | Good | Green |
| ≤ 75 | Moderate | Amber |
| ≤ 115 | Unhealthy | Red |
| > 115 | Hazardous | Purple |

---

## Screenshots

> The app loads your CSV automatically if named `algiers.csv` and placed in the working directory. Otherwise a file picker opens on startup.

---

## Dependencies

| Library | Version | Purpose |
|---|---|---|
| [Weka](https://www.cs.waikato.ac.nz/ml/weka/) | 3.8.x | Machine learning (M5P, Linear Regression, KNN) |
| Java Swing | Built-in | Desktop UI |

---

## Author

Developed as part of a **Time Series Analysis** university project — Algiers, Algeria.

---

## License

MIT License — free to use, modify, and distribute.
