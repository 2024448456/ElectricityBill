package com.example.labassignment_electricbill_azmatunuzma;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spMonth;
    EditText etUnits;
    SeekBar sbRebate;
    TextView tvRebate, tvTotal, tvFinal;
    DBHelper db;
    DBHelper.Bill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        InsetsHelper.apply(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DBHelper(this);

        long id = getIntent().getLongExtra("id", -1);
        bill = db.get(id);
        if (bill == null) {
            finish();
            return;
        }

        spMonth = findViewById(R.id.spMonth);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);

        String[] months = getResources().getStringArray(R.array.months);
        spMonth.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months));
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(bill.month)) {
                spMonth.setSelection(i);
            }
        }

        etUnits.setText(String.valueOf(bill.units));

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebate.setText(String.format(Locale.US, "Rebate: %.1f%%", progress / 10.0));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        sbRebate.setProgress((int) Math.round(bill.rebate * 10));

        showResult(bill.total, bill.finalCost);

        findViewById(R.id.btnUpdate).setOnClickListener(v -> updateBill());

        findViewById(R.id.btnDelete).setOnClickListener(v ->
                new AlertDialog.Builder(DetailActivity.this)
                        .setTitle("Delete record")
                        .setMessage("Are you sure you want to delete this record?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            db.delete(bill.id);
                            Toast.makeText(DetailActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    private void showResult(double total, double finalCost) {
        tvTotal.setText(String.format(Locale.US, "Total charges: RM %.2f", total));
        tvFinal.setText(String.format(Locale.US, "Final cost: RM %.2f", finalCost));
    }

    private void updateBill() {
        String text = etUnits.getText().toString().trim();

        int units;
        try {
            units = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        bill.month = spMonth.getSelectedItem().toString();
        bill.units = units;
        bill.rebate = sbRebate.getProgress() / 10.0;
        bill.total = DBHelper.calculateTotal(units);
        bill.finalCost = DBHelper.calculateFinal(bill.total, bill.rebate);
        db.update(bill);

        showResult(bill.total, bill.finalCost);
        Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}