package com.example.electricitybillcalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.text.DecimalFormat;

public class DetailActivity extends AppCompatActivity {

    private TextView textViewDetailMonth, textViewDetailUnits, textViewDetailRebate;
    private TextView textViewDetailTotalCharges, textViewDetailFinalCost;
    private Button buttonBack;
    private DatabaseHelper databaseHelper;
    private Bill bill;
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Set custom title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
        }

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Get bill ID from intent
        Intent intent = getIntent();
        int billId = intent.getIntExtra("BILL_ID", -1);

        // Get bill from database
        if (billId != -1) {
            bill = databaseHelper.getBillById(billId);
        }

        // Initialize views
        initViews();

        if (bill != null) {
            displayBillDetails();
        }
    }

    private void initViews() {
        textViewDetailMonth = findViewById(R.id.textViewDetailMonth);
        textViewDetailUnits = findViewById(R.id.textViewDetailUnits);
        textViewDetailRebate = findViewById(R.id.textViewDetailRebate);
        textViewDetailTotalCharges = findViewById(R.id.textViewDetailTotalCharges);
        textViewDetailFinalCost = findViewById(R.id.textViewDetailFinalCost);
        buttonBack = findViewById(R.id.buttonBack);

        // Back button
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void displayBillDetails() {
        textViewDetailMonth.setText(bill.getMonth());
        textViewDetailUnits.setText(decimalFormat.format(bill.getUnitsUsed()) + " kWh");
        textViewDetailRebate.setText(decimalFormat.format(bill.getRebatePercentage()) + "%");
        textViewDetailTotalCharges.setText("RM " + decimalFormat.format(bill.getTotalCharges()));
        textViewDetailFinalCost.setText("RM " + decimalFormat.format(bill.getFinalCost()));
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}