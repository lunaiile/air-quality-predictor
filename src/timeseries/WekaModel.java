package timeseries;

import weka.classifiers.Classifier;
import weka.classifiers.trees.M5P;
import weka.classifiers.functions.LinearRegression;
import weka.classifiers.lazy.IBk;
import weka.core.*;

import java.util.ArrayList;

/**
 * Thin wrapper around a Weka regression classifier.
 *
 * Supported model types:
 *   M5P             – M5' model tree  (default, best accuracy)
 *   LINEAR          – Linear regression (fast baseline)
 *   KNN             – k-Nearest Neighbours (k=5)
 */
public class WekaModel {

    public enum ModelType { M5P, LINEAR, KNN }

    private final ModelType type;
    private Classifier      classifier;
    private Instances       structure; // header-only dataset kept for prediction

    public WekaModel(ModelType type) {
        this.type = type;
    }

    // ── Training ──────────────────────────────────────────────────────────────

    /**
     * Train the model on the supplied dataset.
     * The dataset must have its class index already set.
     *
     * @param dataset Weka Instances from FeatureEngineer.buildFeatures()
     * @throws Exception if Weka training fails
     */
    public void train(Instances dataset) throws Exception {
        classifier = buildClassifier();
        classifier.buildClassifier(dataset);

        // Keep a zero-row copy of the header so predict() can build instances
        structure = new Instances(dataset, 0);
    }

    // ── Prediction ────────────────────────────────────────────────────────────

    /**
     * Predict next-day PM2.5 from a feature vector produced by FeatureEngineer.
     *
     * @param features double[10] in the same order as FeatureEngineer attributes
     * @return predicted PM2.5 (clamped to ≥ 0)
     * @throws Exception if prediction fails or model not yet trained
     */
    public double predict(double[] features) throws Exception {
        if (classifier == null) throw new IllegalStateException("Model not trained yet.");

        // Build a single Instance with a missing class value
        double[] row = new double[features.length + 1];
        System.arraycopy(features, 0, row, 0, features.length);
        row[features.length] = Utils.missingValue();

        Instance inst = new DenseInstance(1.0, row);
        inst.setDataset(structure);

        double result = classifier.classifyInstance(inst);
        return Math.max(0, result);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Classifier buildClassifier() throws Exception {
        switch (type) {
            case M5P: {
                M5P m = new M5P();
                m.setOptions(new String[]{"-M", "4.0"}); // min 4 instances per leaf
                return m;
            }
            case LINEAR: {
                LinearRegression lr = new LinearRegression();
                lr.setOptions(new String[]{"-S", "0", "-R", "1.0E-8"});
                return lr;
            }
            case KNN: {
                IBk knn = new IBk();
                knn.setOptions(new String[]{"-K", "5"});
                return knn;
            }
            default:
                throw new IllegalArgumentException("Unknown model type: " + type);
        }
    }

    public ModelType getType() { return type; }
}
