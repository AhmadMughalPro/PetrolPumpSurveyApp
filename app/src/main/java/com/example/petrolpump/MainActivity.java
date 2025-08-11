package com.example.petrolpump;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    ImageView newSurvey, pendingRecord;
    Button logoutBtn;
    SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        newSurvey = findViewById(R.id.newSurvey);
        pendingRecord = findViewById(R.id.pendingRecord);
        logoutBtn= findViewById(R.id.logoutBtn);

        sp= getSharedPreferences("MyPrefs", MODE_PRIVATE);


        newSurvey.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(MainActivity.this, petrolform.class);
                startActivity(intent);
            }
        });
        pendingRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(MainActivity.this, PendingRecords.class);
                startActivity(intent);
            }
        });
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor= sp.edit();
                editor.clear();
                editor.apply();

                Intent intent= new Intent(MainActivity.this, Login.class);
                startActivity(intent);
                finish();
            }
        });

    }
}