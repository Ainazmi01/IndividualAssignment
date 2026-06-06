package com.example.individualassignment_noorziatulain;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    Button btnBack;

    DatabaseHelper db;

    ArrayList<String> displayList;
    ArrayList<Integer> idList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listView);
        btnBack = findViewById(R.id.btnBack);

        db = new DatabaseHelper(this);

        displayList = new ArrayList<>();
        idList = new ArrayList<>();

        loadData();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );

        listView.setAdapter(adapter);

        // BACK BUTTON
        btnBack.setOnClickListener(v -> finish());

        // CLICK ITEM
        listView.setOnItemClickListener((parent, view, position, id) -> {

            if (displayList.get(position).equals("No history found")) {
                return;
            }

            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("id", idList.get(position));
            startActivity(intent);
        });
    }

    private void loadData() {

        Cursor cursor = db.getAllData();

        if (cursor.getCount() == 0) {
            displayList.add("No history found");
            return;
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(5);

            // REQUIRED FORMAT
            String data = month + " - RM " +
                    String.format("%.2f", finalCost);

            displayList.add(data);
            idList.add(id);
        }

        cursor.close();
    }
}