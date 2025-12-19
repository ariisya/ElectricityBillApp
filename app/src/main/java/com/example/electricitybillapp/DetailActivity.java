package com.example.electricitybillapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.electricitybillapp.model.Bill;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_detail);

        TextView tv = findViewById(R.id.tvDetail);
        Button del = findViewById(R.id.btnDelete);

        String id = getIntent().getStringExtra("id");
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Load record details
        db.collection("bills")
                .document(id)
                .get()
                .addOnSuccessListener(d -> {
                    Bill bill = d.toObject(Bill.class);
                    if (bill != null) {
                        tv.setText(
                                "Month: " + bill.month +
                                        "\nUnit: " + bill.unit +
                                        "\nTotal: RM " + String.format(Locale.US, "%.2f", bill.total) +
                                        "\nRebate: " + bill.rebate + "%" +
                                        "\nFinal: RM " + String.format(Locale.US, "%.2f", bill.finalCost)
                        );
                    }
                });

        // DELETE WITH CONFIRMATION
        del.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Record")
                    .setMessage("Are you sure you want to delete this record?")
                    .setPositiveButton("YES, DELETE", (dialog, which) -> {
                        db.collection("bills")
                                .document(id)
                                .delete()
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                    })
                    .setNegativeButton("CANCEL", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }
}
