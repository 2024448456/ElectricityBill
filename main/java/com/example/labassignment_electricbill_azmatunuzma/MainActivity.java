package com.example.labassignment_electricbill_azmatunuzma;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spMonth;
    EditText etUnits;
    SeekBar sbRebate;
    TextView tvRebate, tvTotal, tvFinal;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        InsetsHelper.apply(this);

        db = new DBHelper(this);

        spMonth = findViewById(R.id.spMonth);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);

        spMonth.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                getResources().getStringArray(R.array.months)));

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

        findViewById(R.id.btnCalc).setOnClickListener(v -> calculate());

        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            etUnits.setText("");
            etUnits.setError(null);
            sbRebate.setProgress(0);
            tvTotal.setText("Total charges: -");
            tvFinal.setText("Final cost: -");
        });
    }

    private void calculate() {
        String text = etUnits.getText().toString().trim();

        if (text.isEmpty()) {
            etUnits.setError("Please enter the units used (kWh)");
            return;
        }

        int units;
        try {
            units = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        double rebate = sbRebate.getProgress() / 10.0;
        double total = DBHelper.calculateTotal(units);
        double finalCost = DBHelper.calculateFinal(total, rebate);

        tvTotal.setText(String.format(Locale.US, "Total charges: RM %.2f", total));
        tvFinal.setText(String.format(Locale.US, "Final cost: RM %.2f", finalCost));

        DBHelper.Bill bill = new DBHelper.Bill();
        bill.month = spMonth.getSelectedItem().toString();
        bill.units = units;
        bill.total = total;
        bill.rebate = rebate;
        bill.finalCost = finalCost;
        db.insert(bill);

        Toast.makeText(this, "Saved to history", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "About");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}