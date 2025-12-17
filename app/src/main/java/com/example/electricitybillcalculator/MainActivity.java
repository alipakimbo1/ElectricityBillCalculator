package com.example.electricitybillcalculator;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    // UI Components
    private Spinner spinnerMonth;
    private EditText editTextUnits;
    private SeekBar seekBarRebate;
    private TextView textViewRebateValue;
    private TextView textViewTotalCharges;
    private TextView textViewFinalCost;

    private Button buttonCalculate, buttonSave, buttonHistory, buttonAbout, buttonClear;

    // Database Helper
    private DatabaseHelper databaseHelper;

    // Calculation variables
    private double totalCharges = 0.0;
    private double finalCost = 0.0;
    private double rebatePercentage = 0.0;

    // Decimal formatter
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set custom title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Electricity Bill Calculator");
        }

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Initialize UI components
        initViews();
        setupSpinner();
        setupSeekBar();
        setupButtons();

        // For testing - insert sample data if empty
        if (databaseHelper.getAllBills().isEmpty()) {
            // Uncomment to insert sample data automatically
            // insertSampleData();
        }
    }

    private void initViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebateValue = findViewById(R.id.textViewRebateValue);
        textViewTotalCharges = findViewById(R.id.textViewTotalCharges);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonAbout = findViewById(R.id.buttonAbout);
        buttonClear = findViewById(R.id.buttonClear);

        // Disable save button initially
        buttonSave.setEnabled(false);
    }

    private void setupSpinner() {
        // Set up month spinner with prompt
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // Add a hint/prompt for the spinner (optional)
        spinnerMonth.setPrompt("Select Month");
    }

    private void setupSeekBar() {
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercentage = progress;
                textViewRebateValue.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void setupButtons() {
        // Calculate Button
        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

        // Save Button
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBill();
            }
        });

        // History Button
        buttonHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });

        // About Button
        buttonAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });

        // Clear Button
        buttonClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAll();
            }
        });
    }

    private void calculateBill() {
        // Get selected month
        String selectedMonth = spinnerMonth.getSelectedItem().toString();

        // Check if a month is selected (NOT checking position 0, just if something is selected)
        if (selectedMonth == null || selectedMonth.trim().isEmpty()) {
            showError("Please select a month");
            return;
        }

        // Validate units input
        String unitsStr = editTextUnits.getText().toString().trim();
        if (TextUtils.isEmpty(unitsStr)) {
            showError("Please enter units used");
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
            if (units <= 0) {
                showError("Units must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Invalid units value");
            return;
        }

        // Calculate total charges
        totalCharges = calculateTotalCharges(units);

        // Calculate final cost after rebate
        double rebateAmount = totalCharges * (rebatePercentage / 100);
        finalCost = totalCharges - rebateAmount;

        // Round to 2 decimal places
        totalCharges = Math.round(totalCharges * 100.0) / 100.0;
        finalCost = Math.round(finalCost * 100.0) / 100.0;

        // Display results
        textViewTotalCharges.setText("RM " + decimalFormat.format(totalCharges));
        textViewFinalCost.setText("RM " + decimalFormat.format(finalCost));

        // Enable save button
        buttonSave.setEnabled(true);

        // Debug output
        Log.d("Calculation", String.format(
                "Month: %s, Units: %.2f, Rebate: %.1f%%, Total: RM %.2f, Final: RM %.2f",
                selectedMonth, units, rebatePercentage, totalCharges, finalCost));
    }

    private double calculateTotalCharges(double units) {
        double charges = 0.0;
        double remainingUnits = units;

        // From PDF table:
        // Block 1: First 200 kWh = 21.8 sen/kWh = 0.218 RM/kWh
        // Block 2: Next 100 kWh (201-300) = 33.4 sen/kWh = 0.334 RM/kWh
        // Block 3: Next 300 kWh (301-600) = 51.6 sen/kWh = 0.516 RM/kWh
        // Block 4: Next 300 kWh (601-900) = 54.6 sen/kWh = 0.546 RM/kWh

        // Block 4: 601-900 kWh (and above)
        if (remainingUnits > 900) {
            charges += (remainingUnits - 900) * 0.546;
            remainingUnits = 900;
        }

        // Block 3: 601-900 kWh
        if (remainingUnits > 600) {
            charges += (remainingUnits - 600) * 0.516;
            remainingUnits = 600;
        }

        // Block 2: 301-600 kWh
        if (remainingUnits > 300) {
            charges += (remainingUnits - 300) * 0.334;
            remainingUnits = 300;
        }

        // Block 1: 1-300 kWh
        if (remainingUnits > 200) {
            // First 200 kWh at 0.218
            charges += 200 * 0.218;
            // Remaining (201-300) at 0.218 (as per PDF example for 250 units)
            charges += (remainingUnits - 200) * 0.218;
        } else {
            // All units in first 200 block
            charges += remainingUnits * 0.218;
        }

        return Math.round(charges * 100.0) / 100.0; // Round to 2 decimal places
    }

    private void saveBill() {
        if (totalCharges == 0.0) {
            showError("Please calculate bill first");
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        String unitsStr = editTextUnits.getText().toString().trim();
        double units = Double.parseDouble(unitsStr);

        // Save to database
        long id = databaseHelper.insertBill(month, units, rebatePercentage, totalCharges, finalCost);

        if (id != -1) {
            Toast.makeText(this, "Bill saved successfully!", Toast.LENGTH_SHORT).show();
            buttonSave.setEnabled(false);

            // Optional: Clear after saving
            // clearAll();
        } else {
            showError("Failed to save bill");
        }
    }

    private void clearAll() {
        // Reset all fields
        spinnerMonth.setSelection(0);
        editTextUnits.setText("");
        seekBarRebate.setProgress(0);
        textViewRebateValue.setText("Rebate: 0%");
        textViewTotalCharges.setText("RM 0.00");
        textViewFinalCost.setText("RM 0.00");

        totalCharges = 0.0;
        finalCost = 0.0;
        rebatePercentage = 0.0;

        buttonSave.setEnabled(false);
    }

    private void showError(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // TEST FUNCTION - For sample data from PDF
    private void insertSampleData() {
        // Sample data from PDF assignment
        String[] months = {"January", "February", "March", "April", "May"};
        double[] units = {150, 250, 467, 551, 115};
        double[] rebates = {5, 3, 0, 2, 1};

        for (int i = 0; i < months.length; i++) {
            double total = calculateTotalCharges(units[i]);
            double finalCost = total - (total * (rebates[i] / 100));

            databaseHelper.insertBill(months[i], units[i], rebates[i], total, finalCost);
        }

        Toast.makeText(this, "Sample data inserted!", Toast.LENGTH_SHORT).show();
    }

    // TEST FUNCTION - Verify calculations match PDF
    private void testCalculations() {
        double[] testUnits = {150, 250, 467, 551, 115};
        double[] expected = {32.00, 60.30, 163.17, 206.52, 25.07};

        for (int i = 0; i < testUnits.length; i++) {
            double calculated = calculateTotalCharges(testUnits[i]);
            boolean correct = Math.abs(calculated - expected[i]) < 0.01;

            Log.d("Test", String.format(
                    "Units: %.0f, Calculated: RM %.2f, Expected: RM %.2f, %s",
                    testUnits[i], calculated, expected[i], correct ? "✓ PASS" : "✗ FAIL"));
        }
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}