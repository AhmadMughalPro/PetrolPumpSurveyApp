package com.example.petrolpump;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);

        SharedPreferences sp=getSharedPreferences("MyPrefs", MODE_PRIVATE);
        Boolean isLoggedin = sp.getBoolean("isLoggedin", false);
        new Handler().postDelayed(()-> {
            if (isLoggedin){
                startActivity(new Intent(SplashScreen.this, MainActivity.class));
            }else{
                startActivity(new Intent(SplashScreen.this, Login.class));
            }
            finish();
        },1500);

    }
}