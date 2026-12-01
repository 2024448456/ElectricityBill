package com.example.labassignment_electricbill_azmatunuzma;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    ListView lvBills;
    TextView tvEmpty;
    DBHelper db;
    List<DBHelper.Bill> bills;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        InsetsHelper.apply(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DBHelper(this);
        lvBills = findViewById(R.id.lvBills);
        tvEmpty = findViewById(R.id.tvEmpty);

        lvBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("id", bills.get(position).id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        bills = db.getAll();

        List<Map<String, String>> data = new ArrayList<>();
        for (DBHelper.Bill b : bills) {
            Map<String, String> row = new HashMap<>();
            row.put("month", b.month);
            row.put("cost", String.format(Locale.US, "RM %.2f", b.finalCost));
            data.add(row);
        }

        lvBills.setAdapter(new SimpleAdapter(this, data, R.layout.row_bill,
                new String[]{"month", "cost"},
                new int[]{R.id.tvRowMonth, R.id.tvRowCost}));

        // Kalau tiada data, tunjuk mesej kosong
        tvEmpty.setVisibility(bills.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
