package com.example.electricitybillapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.electricitybillapp.model.Bill;
import com.google.firebase.firestore.*;
import java.util.*;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<String> list;
    ArrayList<String> ids;
    ArrayAdapter<String> adapter;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listView);
        list = new ArrayList<>();
        ids = new ArrayList<>();
        db = FirebaseFirestore.getInstance();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, list);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((a, v, pos, l) -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("id", ids.get(pos));
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    void loadData() {
        list.clear();
        ids.clear();

        db.collection("bills")
                .get()
                .addOnSuccessListener(q -> {
                    for (QueryDocumentSnapshot d : q) {

                        double finalCost = d.getDouble("finalCost");

                        list.add(
                                d.getString("month") +
                                        " - RM " +
                                        String.format(Locale.US, "%.2f", finalCost)
                        );

                        ids.add(d.getId());
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
