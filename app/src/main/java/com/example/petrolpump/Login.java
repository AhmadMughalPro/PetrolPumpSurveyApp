package com.example.petrolpump;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class Login extends AppCompatActivity {

    EditText username, pass;
    Button loginBtn;
    SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);


        username=findViewById(R.id.name1);
        pass=findViewById(R.id.password1);
        loginBtn=findViewById(R.id.btn1);


        sp= getSharedPreferences("MyPrefs", MODE_PRIVATE);


        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputUsername = username.getText().toString().trim();
                String inputPassword = pass.getText().toString().trim();

                if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
                    Toast.makeText(Login.this, "Please enter username and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiServices apiService = RetrofitClient.getInstance().create(ApiServices.class);

                Call<LoginResponse> call = apiService.loginUser(inputUsername, inputPassword);

                call.enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            if (response.body().getStatus().equalsIgnoreCase("success")) {


                                SharedPreferences.Editor editor = sp.edit();
                                editor.putString("username", inputUsername);
                                editor.putBoolean("isLoggedIn", true);
                                editor.apply();

                                Toast.makeText(Login.this, "Login Success", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(Login.this, MainActivity.class));
                                finish();
                            } else {
                                Toast.makeText(Login.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(Login.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                            Log.e("SERVER_RESPONSE", "Code: " + response.code() + ", Error body: " + response.errorBody());
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        Log.d("onFailure", t.getMessage());
                        Toast.makeText(Login.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
}