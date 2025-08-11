package com.example.petrolpump;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PendingRecords extends AppCompatActivity {
    List<SurveyModel> dataList;
    RecyclerView recyclerView;
    SurveyAdapters adapter;
    SharedPreferences sp;
    Button backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pending_records);

        recyclerView = findViewById(R.id.myRecyclerView);
        backBtn=findViewById(R.id.backBtn);

        sp = getSharedPreferences("MyPrefs", MODE_PRIVATE);

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PendingRecords.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });


        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        dataList = getSignupData();
        adapter = new SurveyAdapters(this, dataList);
        recyclerView.setAdapter(adapter);

        adapter.setOnUploadClickListener((user, position) -> {
            uploadToServer(user, position);
        });

    }
    private List<SurveyModel> getSignupData(){
        MyDatabaseHelper dbHelper = new MyDatabaseHelper(this);
        SQLiteDatabase db=null;
        Cursor cursor=null;
        List<SurveyModel> dataList= new ArrayList<>();
        try {
            db =dbHelper.openDatabase();
            if (db==null){
                Toast.makeText(this, "Data base is not accesible for reading", Toast.LENGTH_SHORT).show();
                return dataList;
            }

            cursor = db.rawQuery("SELECT " + MyDatabaseHelper.COLUMN_ID + ", " +
                    MyDatabaseHelper.COLUMN_USER_DATA_JSON + ", " +
                    MyDatabaseHelper.COLUMN_IMAGE_PATH +
                    " FROM " + "signupData", null);

            if(cursor!=null && cursor.moveToFirst()){
                do {
                    int id= cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_ID));
                    String jsonDataString= cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_USER_DATA_JSON));
                    String imagePath= cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_IMAGE_PATH));

                    String name="N/A";
                    String brand="N/A";
                    int noOfMachines=0;
                    String companyName="N/A";
                    String machineModel="N/A";
                    String noc="N/A";
                    String kForm="N/A";
                    String ownerName="N/A";
                    String cnic="N/A";
                    String phone="N/A";
                    double latitude=0.0;
                    double longitude=0.0;

                    try {
                        JSONObject userJson = new JSONObject(jsonDataString);

                        if (userJson.has("name")) {
                            name = userJson.getString("name");
                        } else {
                            Log.w("MainPage", "JSON missing 'name' field for ID: " + id);
                        }

                        // Extract other fields for UserModel (even if not displayed directly in RecyclerView)
                        if (userJson.has("brand")) brand = userJson.getString("brand");
                        if (userJson.has("noOfMachines")) noOfMachines = userJson.getInt("noOfMachines");
                        if (userJson.has("companyName")) companyName = userJson.getString("companyName");
                        if (userJson.has("machineModel")) machineModel = userJson.getString("machineModel");
                        if (userJson.has("noc")) noc = userJson.getString("noc");
                        if (userJson.has("kForm")) kForm = userJson.getString("kForm");
                        if (userJson.has("ownerName")) ownerName = userJson.getString("ownerName");
                        if (userJson.has("cnic")) cnic = userJson.getString("cnic");
                        if (userJson.has("phone")) phone = userJson.getString("phone");
                        if (userJson.has("latitude")) latitude = userJson.getDouble("latitude");
                        if (userJson.has("longitude")) longitude = userJson.getDouble("longitude");

                        Log.d("MainPage", "Parsed Name: " + name + ", ImagePath: " + imagePath);

                    } catch (JSONException e) {
                        Log.e("MainPage", "Error parsing JSON data for ID: " + id + ". Raw JSON: " + jsonDataString + ". Error: " + e.getMessage(), e);
                        Toast.makeText(PendingRecords.this, "Data error for user ID " + id + ": " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        continue;
                    }
                    dataList.add(new SurveyModel(id, name, imagePath, brand, noOfMachines, companyName, machineModel, noc, kForm, ownerName, cnic, phone, latitude, longitude));
                }while (cursor.moveToNext());
            }else {
                Log.d("PendingRecords", "Cursor is null or has no data for signup_details.");
            }
        }catch (IllegalArgumentException e){
            Toast.makeText(this, "Database schema error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }catch (Exception e) {
        Log.e("MainPage", "An unexpected error occurred in getSignupData(): " + e.getMessage(), e);
        Toast.makeText(this, "An error occurred fetching data.", Toast.LENGTH_LONG).show();
        }finally {
            if (cursor != null) {
                cursor.close();
                Log.d("MainPage", "Cursor closed.");
            }
            if (db != null) {
                db.close();
                Log.d("MainPage", "Database closed.");
            }
        }
        return dataList;
    }


    private void uploadToServer(SurveyModel user, int position) {
        File imageFile = new File(user.getImagePath());

        if (!imageFile.exists()) {
            Toast.makeText(this, "Image file not found", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
        MultipartBody.Part body = MultipartBody.Part.createFormData("imageFile", imageFile.getName(), requestFile);



        String userJson = getUserJson(user);
        RequestBody jsonBody = RequestBody.create(MediaType.parse("text/plain"), userJson);


        ApiServices service = RetrofitClient.getInstance().create(ApiServices.class);
        Call<String> call = service.uploadData(jsonBody, body);

        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(PendingRecords.this, "Uploaded successfully", Toast.LENGTH_SHORT).show();
                    adapter.removeItem(position);
                    MyDatabaseHelper dbHelper = new MyDatabaseHelper(PendingRecords.this);
                    dbHelper.deleteRecordById(user.getId());

                } else {
                    Toast.makeText(PendingRecords.this, "Upload failed: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                Toast.makeText(PendingRecords.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getUserJson(SurveyModel user) {
        JSONObject json = new JSONObject();
        try {
            json.put("name", user.getName());
            json.put("brand", user.getBrand());
            json.put("noOfMachines", user.getNoOfMachines());
            json.put("companyName", user.getCompanyName());
            json.put("machineModel", user.getMachineModel());
            json.put("noc", user.getNoc());
            json.put("kForm", user.getkForm());
            json.put("ownerName", user.getOwnerName());
            json.put("cnic", user.getCnic());
            json.put("phone", user.getPhone());
            json.put("latitude", user.getLatitude());
            json.put("longitude", user.getLongitude());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return json.toString();
    }


}