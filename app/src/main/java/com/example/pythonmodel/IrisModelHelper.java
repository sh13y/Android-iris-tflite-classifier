package com.example.pythonmodel;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

/**
 * Helper class for loading and running the TensorFlow Lite model
 * Model: Iris Flower Classification
 * Input: 4 float values (sepal length, sepal width, petal length, petal width)
 * Output: 3 float values (probabilities for Setosa, Versicolor, Virginica)
 */
public class IrisModelHelper {
    
    private Interpreter tflite;
    private static final String MODEL_PATH = "iris_model.tflite";
    
    // Normalization parameters (from training)
    // These values come from the StandardScaler used during training
    private static final float[] MEAN = {5.84333333f, 3.05733333f, 3.758f, 1.19933333f};
    private static final float[] STD = {0.82530129f, 0.43441097f, 1.75940407f, 0.75969263f};
    
    // Class names
    private static final String[] CLASS_NAMES = {"Setosa", "Versicolor", "Virginica"};
    
    /**
     * Initialize the TensorFlow Lite interpreter
     * @param context Application context
     * @throws IOException if model file cannot be loaded
     */
    public IrisModelHelper(Context context) throws IOException {
        tflite = new Interpreter(loadModelFile(context.getAssets()));
    }
    
    /**
     * Load the TFLite model from assets
     */
    private MappedByteBuffer loadModelFile(AssetManager assetManager) throws IOException {
        AssetFileDescriptor fileDescriptor = assetManager.openFd(MODEL_PATH);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }
    
    /**
     * Normalize input features using mean and standard deviation
     * Formula: (value - mean) / std
     */
    private float[] normalizeInput(float[] input) {
        float[] normalized = new float[4];
        for (int i = 0; i < 4; i++) {
            normalized[i] = (input[i] - MEAN[i]) / STD[i];
        }
        return normalized;
    }
    
    /**
     * Run inference on the model
     * @param sepalLength Sepal length in cm
     * @param sepalWidth Sepal width in cm
     * @param petalLength Petal length in cm
     * @param petalWidth Petal width in cm
     * @return PredictionResult containing class name and confidence
     */
    public PredictionResult predict(float sepalLength, float sepalWidth, 
                                   float petalLength, float petalWidth) {
        // Prepare input
        float[] input = {sepalLength, sepalWidth, petalLength, petalWidth};
        float[] normalizedInput = normalizeInput(input);
        
        // Reshape for model (batch size = 1)
        float[][] inputArray = new float[1][4];
        inputArray[0] = normalizedInput;
        
        // Prepare output
        float[][] output = new float[1][3];
        
        // Run inference
        tflite.run(inputArray, output);
        
        // Find predicted class
        int predictedClass = 0;
        float maxConfidence = output[0][0];
        
        for (int i = 1; i < 3; i++) {
            if (output[0][i] > maxConfidence) {
                maxConfidence = output[0][i];
                predictedClass = i;
            }
        }
        
        return new PredictionResult(
            CLASS_NAMES[predictedClass],
            maxConfidence,
            output[0]
        );
    }
    
    /**
     * Close the interpreter to free resources
     */
    public void close() {
        if (tflite != null) {
            tflite.close();
            tflite = null;
        }
    }
    
    /**
     * Result class to hold prediction information
     */
    public static class PredictionResult {
        private String className;
        private float confidence;
        private float[] allProbabilities;
        
        public PredictionResult(String className, float confidence, float[] allProbabilities) {
            this.className = className;
            this.confidence = confidence;
            this.allProbabilities = allProbabilities;
        }
        
        public String getClassName() {
            return className;
        }
        
        public float getConfidence() {
            return confidence;
        }
        
        public float[] getAllProbabilities() {
            return allProbabilities;
        }
        
        public String getFormattedConfidence() {
            return String.format("%.1f%%", confidence * 100);
        }
        
        public String getDetailedResults() {
            return String.format(
                "Setosa: %.1f%%\nVersicolor: %.1f%%\nVirginica: %.1f%%",
                allProbabilities[0] * 100,
                allProbabilities[1] * 100,
                allProbabilities[2] * 100
            );
        }
    }
}
