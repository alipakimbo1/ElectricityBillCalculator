package com.example.electricitybillcalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import java.util.List;
import java.text.DecimalFormat;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewHistory;
    private TextView textViewEmpty;
    private Button buttonBack;
    private DatabaseHelper databaseHelper;
    private BillAdapter adapter;
    private List<Bill> billList;
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);


        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill History");
        }


        databaseHelper = new DatabaseHelper(this);


        listViewHistory = findViewById(R.id.listViewHistory);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        buttonBack = findViewById(R.id.buttonBackHistory);


        loadBills();


        if (billList.isEmpty()) {
            textViewEmpty.setVisibility(View.VISIBLE);
            listViewHistory.setVisibility(View.GONE);
        } else {
            textViewEmpty.setVisibility(View.GONE);
            listViewHistory.setVisibility(View.VISIBLE);

            adapter = new BillAdapter(this, billList);
            listViewHistory.setAdapter(adapter);


            listViewHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Bill selectedBill = billList.get(position);
                    openDetailActivity(selectedBill.getId());
                }
            });
        }


        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadBills() {
        billList = databaseHelper.getAllBills();
    }

    private void openDetailActivity(int billId) {
        Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
        intent.putExtra("BILL_ID", billId);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadBills();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}