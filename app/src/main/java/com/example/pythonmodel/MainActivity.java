package com.example.pythonmodel;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText inputSepalLength, inputSepalWidth, inputPetalLength, inputPetalWidth;
    private Button btnPredict;
    private TextView txtResult, txtConfidence, txtDetailedResults;
    private IrisModelHelper modelHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        initializeViews();

        // Load the TensorFlow Lite model
        try {
            modelHelper = new IrisModelHelper(this);
            Toast.makeText(this, "Model loaded successfully!", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Error loading model: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }

        // Set up button click listener
        btnPredict.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performPrediction();
            }
        });
    }

    private void initializeViews() {
        inputSepalLength = findViewById(R.id.inputSepalLength);
        inputSepalWidth = findViewById(R.id.inputSepalWidth);
        inputPetalLength = findViewById(R.id.inputPetalLength);
        inputPetalWidth = findViewById(R.id.inputPetalWidth);
        btnPredict = findViewById(R.id.btnPredict);
        txtResult = findViewById(R.id.txtResult);
        txtConfidence = findViewById(R.id.txtConfidence);
        txtDetailedResults = findViewById(R.id.txtDetailedResults);
    }

    private void performPrediction() {
        // Check if model is loaded
        if (modelHelper == null) {
            Toast.makeText(this, "Model not loaded. Please restart the app.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Get input values
            float sepalLength = Float.parseFloat(inputSepalLength.getText().toString());
            float sepalWidth = Float.parseFloat(inputSepalWidth.getText().toString());
            float petalLength = Float.parseFloat(inputPetalLength.getText().toString());
            float petalWidth = Float.parseFloat(inputPetalWidth.getText().toString());

            // Validate input ranges (approximate valid ranges for iris dataset)
            if (!validateInput(sepalLength, sepalWidth, petalLength, petalWidth)) {
                return;
            }

            // Run prediction
            IrisModelHelper.PredictionResult result = modelHelper.predict(
                sepalLength, sepalWidth, petalLength, petalWidth
            );

            // Display results
            displayResults(result);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Prediction error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private boolean validateInput(float sepalLength, float sepalWidth, 
                                  float petalLength, float petalWidth) {
        // Basic validation (iris dataset typically has values in these ranges)
        if (sepalLength < 4.0 || sepalLength > 8.0) {
            Toast.makeText(this, "Sepal length should be between 4-8 cm", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (sepalWidth < 2.0 || sepalWidth > 4.5) {
            Toast.makeText(this, "Sepal width should be between 2-4.5 cm", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (petalLength < 1.0 || petalLength > 7.0) {
            Toast.makeText(this, "Petal length should be between 1-7 cm", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (petalWidth < 0.1 || petalWidth > 3.0) {
            Toast.makeText(this, "Petal width should be between 0.1-3 cm", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void displayResults(IrisModelHelper.PredictionResult result) {
        // Display predicted class
        txtResult.setText("Predicted Species: " + result.getClassName());
        
        // Display confidence
        txtConfidence.setText("Confidence: " + result.getFormattedConfidence());
        
        // Display detailed probabilities
        txtDetailedResults.setText("All Probabilities:\n" + result.getDetailedResults());
        
        // Change text color based on confidence
        int color;
        if (result.getConfidence() >= 0.8) {
            color = getResources().getColor(android.R.color.holo_green_dark);
        } else if (result.getConfidence() >= 0.6) {
            color = getResources().getColor(android.R.color.holo_orange_dark);
        } else {
            color = getResources().getColor(android.R.color.holo_red_dark);
        }
        txtResult.setTextColor(color);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Release model resources
        if (modelHelper != null) {
            modelHelper.close();
        }
    }
}