package com.example.electricitybillapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.electricitybillapp.model.Bill;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnit;
    SeekBar seekRebate;
    TextView tvRebateValue, tvResult;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvResult = findViewById(R.id.tvResult);
        db = FirebaseFirestore.getInstance();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                Arrays.asList("Jan","Feb","Mar","Apr","May","Jun",
                        "Jul","Aug","Sep","Oct","Nov","Dec"));
        spinnerMonth.setAdapter(adapter);

        // Show selected rebate %
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateValue.setText(progress + " %");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.btnCalc).setOnClickListener(v -> calculate());
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    void calculate() {
        if (etUnit.getText().toString().isEmpty()) {
            etUnit.setError("Enter unit");
            return;
        }

        double unit = Double.parseDouble(etUnit.getText().toString());

        double total = unit <= 200 ? unit * 0.218 :
                unit <= 300 ? 200 * 0.218 + (unit - 200) * 0.334 :
                        200 * 0.218 + 100 * 0.334 + (unit - 300) * 0.516;

        int rebatePercent = seekRebate.getProgress(); // 0–5
        double rebate = rebatePercent / 100.0;

        double finalCost = total - (total * rebate);

        tvResult.setText(
                "Total: RM " + String.format("%.2f", total) +
                        "\nRebate: " + rebatePercent + "%" +
                        "\nFinal: RM " + String.format("%.2f", finalCost)
        );

        Bill bill = new Bill();
        bill.month = spinnerMonth.getSelectedItem().toString();
        bill.unit = unit;
        bill.total = total;
        bill.rebate = rebatePercent;
        bill.finalCost = finalCost;

        db.collection("bills").add(bill);
    }
}
