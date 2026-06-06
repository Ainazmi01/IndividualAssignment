package com.example.individualassignment_noorziatulain;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    TextView txtId;
    EditText edtMonth, edtUnit, edtRebate, edtTotal, edtFinal;
    Button btnUpdate, btnDelete;

    DatabaseHelper db;
    int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        db = new DatabaseHelper(this);

        txtId = findViewById(R.id.txtId);
        edtMonth = findViewById(R.id.edtMonth);
        edtUnit = findViewById(R.id.edtUnit);
        edtRebate = findViewById(R.id.edtRebate);
        edtTotal = findViewById(R.id.edtTotal);
        edtFinal = findViewById(R.id.edtFinal);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        id = getIntent().getIntExtra("id", -1);

        loadData();

        // UPDATE
        btnUpdate.setOnClickListener(v -> {

            boolean result = db.updateData(
                    id,
                    edtMonth.getText().toString(),
                    Integer.parseInt(edtUnit.getText().toString()),
                    Double.parseDouble(edtRebate.getText().toString()),
                    Double.parseDouble(edtTotal.getText().toString()),
                    Double.parseDouble(edtFinal.getText().toString())
            );

            Toast.makeText(this,
                    result ? "Updated Successfully" : "Update Failed",
                    Toast.LENGTH_SHORT).show();
        });

        // DELETE
        btnDelete.setOnClickListener(v -> {

            boolean result = db.deleteData(id);

            Toast.makeText(this,
                    result ? "Deleted Successfully" : "Delete Failed",
                    Toast.LENGTH_SHORT).show();

            if (result) finish();
        });
    }

    private void loadData() {

        Cursor cursor = db.getAllData();

        while (cursor.moveToNext()) {

            if (cursor.getInt(0) == id) {

                txtId.setText("ID: " + id);

                edtMonth.setText(cursor.getString(1));
                edtUnit.setText(String.valueOf(cursor.getInt(2)));
                edtRebate.setText(String.valueOf(cursor.getDouble(3)));
                edtTotal.setText(String.valueOf(cursor.getDouble(4)));
                edtFinal.setText(String.valueOf(cursor.getDouble(5)));
            }
        }

        cursor.close();
    }
}