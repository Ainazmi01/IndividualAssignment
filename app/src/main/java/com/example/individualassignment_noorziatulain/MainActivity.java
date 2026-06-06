package com.example.individualassignment_noorziatulain;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import androidx.core.view.GravityCompat;

public class MainActivity extends AppCompatActivity {

    Spinner spMonth;
    EditText edtUnit;
    SeekBar seekBarRebate;

    TextView txtRebate, txtTotalCharge, txtFinalCost;

    Button btnCalculate, btnSave, btnMenu;

    DatabaseHelper db;

    DrawerLayout drawerLayout;
    NavigationView navigationView;

    double totalCharge = 0;
    double finalCost = 0;
    int rebateValue = 0;
    boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        // UI
        spMonth = findViewById(R.id.spMonth);
        edtUnit = findViewById(R.id.edtUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);

        txtRebate = findViewById(R.id.txtRebate);
        txtTotalCharge = findViewById(R.id.txtTotalCharge);
        txtFinalCost = findViewById(R.id.txtFinalCost);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnMenu = findViewById(R.id.btnMenu);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navView);

        // MONTH LIST
        String[] months = {
                "January","February","March","April",
                "May","June","July","August",
                "September","October","November","December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMonth.setAdapter(adapter);

        // REBATE
        seekBarRebate.setMax(5);
        txtRebate.setText("Rebate: 0%");

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebateValue = progress;
                txtRebate.setText("Rebate: " + rebateValue + "%");
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // OPEN SIDEBAR
        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        // SIDEBAR CLICK
        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_history) {
                startActivity(new Intent(this, HistoryActivity.class));
            }

            if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutActivity.class));
            }

            drawerLayout.closeDrawers();
            return true;
        });

        // CALCULATE
        btnCalculate.setOnClickListener(v -> {

            String unitText = edtUnit.getText().toString().trim();

            if (unitText.isEmpty()) {
                edtUnit.setError("Enter unit (1–1000)");
                return;
            }

            int unit;

            try {
                unit = Integer.parseInt(unitText);
            } catch (Exception e) {
                edtUnit.setError("Invalid number");
                return;
            }

            if (unit < 1 || unit > 1000) {
                edtUnit.setError("Unit must be 1–1000");
                return;
            }

            totalCharge = calculateCharge(unit);

            finalCost = totalCharge - (totalCharge * rebateValue / 100.0);

            totalCharge = Math.round(totalCharge * 100.0) / 100.0;
            finalCost = Math.round(finalCost * 100.0) / 100.0;

            txtTotalCharge.setText("Total Charges: RM " + String.format("%.2f", totalCharge));
            txtFinalCost.setText("Final Cost: RM " + String.format("%.2f", finalCost));

            isCalculated = true;

            Toast.makeText(this, "Calculation done", Toast.LENGTH_SHORT).show();
        });

        // BUTTON SAVE
        btnSave.setOnClickListener(v -> {

            if (!isCalculated) {
                Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
                return;
            }

            int unit = Integer.parseInt(edtUnit.getText().toString().trim());
            String month = spMonth.getSelectedItem().toString();

            boolean success = db.insertData(
                    month,
                    unit,
                    rebateValue,
                    totalCharge,
                    finalCost
            );

            Toast.makeText(this,
                    success ? "Saved successfully" : "Save failed",
                    Toast.LENGTH_SHORT).show();

            if (success) {
                edtUnit.setText("");
                seekBarRebate.setProgress(0);

                txtTotalCharge.setText("Total Charges: RM 0.00");
                txtFinalCost.setText("Final Cost: RM 0.00");

                totalCharge = 0;
                finalCost = 0;
                rebateValue = 0;
                isCalculated = false;
            }
        });
    }

    // CALCULATION
    private double calculateCharge(int unit) {

        double charge = 0;
        int remaining = unit;

        int b1 = Math.min(remaining, 200);
        charge += b1 * 0.218;
        remaining -= b1;

        if (remaining > 0) {
            int b2 = Math.min(remaining, 100);
            charge += b2 * 0.334;
            remaining -= b2;
        }

        if (remaining > 0) {
            int b3 = Math.min(remaining, 300);
            charge += b3 * 0.516;
            remaining -= b3;
        }

        if (remaining > 0) {
            charge += remaining * 0.546;
        }

        return charge;
    }
}