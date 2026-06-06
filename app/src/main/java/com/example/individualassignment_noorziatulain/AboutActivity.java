package com.example.individualassignment_noorziatulain;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    Button btnBack;
    TextView txtGithub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        btnBack = findViewById(R.id.btnBack);
        txtGithub = findViewById(R.id.txtGithub);

        // BACK BUTTON
        btnBack.setOnClickListener(v -> finish());

        // Open GitHub link
        txtGithub.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/Ainazmi01/IndividualAssignment"));
            startActivity(intent);
        });
    }
}