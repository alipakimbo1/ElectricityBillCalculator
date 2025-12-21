package com.example.electricitybillcalculator;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DecimalFormat;

public class DetailActivity extends AppCompatActivity {

    private TextView textViewDetailMonth, textViewDetailUnits, textViewDetailRebate;
    private TextView textViewDetailTotalCharges, textViewDetailFinalCost;
    private Button buttonBack, buttonEdit, buttonDelete;
    private DatabaseHelper databaseHelper;
    private Bill bill;
    private int billId;
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
        }

        databaseHelper = new DatabaseHelper(this);

        Intent intent = getIntent();
        billId = intent.getIntExtra("BILL_ID", -1);

        initViews();

        loadBillData();
    }

    private void initViews() {
        textViewDetailMonth = findViewById(R.id.textViewDetailMonth);
        textViewDetailUnits = findViewById(R.id.textViewDetailUnits);
        textViewDetailRebate = findViewById(R.id.textViewDetailRebate);
        textViewDetailTotalCharges = findViewById(R.id.textViewDetailTotalCharges);
        textViewDetailFinalCost = findViewById(R.id.textViewDetailFinalCost);

        buttonBack = findViewById(R.id.buttonBack);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editBill();
            }
        });

        buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteBill();
            }
        });
    }

    private void loadBillData() {
        if (billId != -1) {
            bill = databaseHelper.getBillById(billId);
            if (bill != null) {
                displayBillDetails();
            } else {
                Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Invalid bill ID", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void displayBillDetails() {
        textViewDetailMonth.setText(bill.getMonth());
        textViewDetailUnits.setText(decimalFormat.format(bill.getUnitsUsed()) + " kWh");
        textViewDetailRebate.setText(decimalFormat.format(bill.getRebatePercentage()) + "%");
        textViewDetailTotalCharges.setText("RM " + decimalFormat.format(bill.getTotalCharges()));
        textViewDetailFinalCost.setText("RM " + decimalFormat.format(bill.getFinalCost()));
    }

    private void editBill() {
        Intent intent = new Intent(DetailActivity.this, MainActivity.class);
        intent.putExtra("EDIT_BILL_ID", billId);
        startActivity(intent);
        finish();
    }

    private void deleteBill() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill? This action cannot be undone.")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean deleted = databaseHelper.deleteBill(billId);
                        if (deleted) {
                            Toast.makeText(DetailActivity.this,
                                    "Bill deleted successfully", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(DetailActivity.this,
                                    "Failed to delete bill", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}