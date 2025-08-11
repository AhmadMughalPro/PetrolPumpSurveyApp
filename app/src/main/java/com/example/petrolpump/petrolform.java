package com.example.petrolpump;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.petrolpump.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class petrolform extends AppCompatActivity {

    ImageView clickPic;
    TextView latlong;
    Button btnSubmit;
    EditText namePp, brandPp, noOfMachinePp, companyNamePp, modelNoPp, nocPp, kformPp, ownerPp, cnicPp, phonePp;
    Bitmap capturedImage= null;
    FusedLocationProviderClient flc;
    double currentLat = 0.0;
    double currentLng = 0.0;
    MyDatabaseHelper dbHelper;
    ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_petrolform);

        clickPic = findViewById(R.id.imageView2);
        latlong = findViewById(R.id.latLong);
        namePp = findViewById(R.id.namePp);
        brandPp = findViewById(R.id.brandPp);
        noOfMachinePp = findViewById(R.id.noOfMachinePp);
        companyNamePp = findViewById(R.id.companyNamePp);
        modelNoPp = findViewById(R.id.modelNoPp);
        nocPp = findViewById(R.id.nocPp);
        kformPp = findViewById(R.id.kformPp);
        ownerPp = findViewById(R.id.ownerPp);
        cnicPp = findViewById(R.id.cnicPp);
        phonePp = findViewById(R.id.phonePp);
        btnSubmit=findViewById(R.id.btnSubmit);


        flc = LocationServices.getFusedLocationProviderClient(this);
        dbHelper = new MyDatabaseHelper(this);


        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        capturedImage = (Bitmap) extras.get("data");
                        clickPic.setImageBitmap(capturedImage);
                    }
                }
        );

        clickPic.setOnClickListener(view -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.CAMERA},
                        101);
                return;
            }

            flc.getLastLocation()
                    .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                currentLat = location.getLatitude();
                                currentLng = location.getLongitude();
                                String locText = "Lat: " + currentLat + ", Lng: " + currentLng;
                                latlong.setText(locText);
                                Toast.makeText(petrolform.this, locText, Toast.LENGTH_SHORT).show();

                                openCamera();
                            } else {
                                Toast.makeText(petrolform.this, "Location not found. Try again.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String name=namePp.getText().toString();
                    String brand=brandPp.getText().toString();
                    int machineNo= Integer.parseInt(noOfMachinePp.getText().toString());
                    String company= companyNamePp.getText().toString();
                    String modelNo= modelNoPp.getText().toString();
                    String noc= nocPp.getText().toString();
                    String kForm= kformPp.getText().toString();
                    String owner= ownerPp.getText().toString();
                    String cnic = cnicPp.getText().toString().trim();
                    String number = phonePp.getText().toString().trim();

                    String imagePath= "";
                    if (capturedImage != null) {
                        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                        File file = new File(getFilesDir(), "IMG_" + timeStamp + ".jpg");
                        try {
                            FileOutputStream fos = new FileOutputStream(file);
                            capturedImage.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                            fos.flush();
                            fos.close();
                            imagePath = file.getAbsolutePath();
                        } catch (IOException e) {
                            Log.e("PetrolForm", "Error saving image: " + e.getMessage());
                            Toast.makeText(petrolform.this, "Error saving image.", Toast.LENGTH_SHORT).show();
                        }
                    }
                    JSONObject userData = new JSONObject();
                    userData.put("name", name);
                    userData.put("Brand", brand);
                    userData.put("noOfMachines", machineNo);
                    userData.put("company",company);
                    userData.put("modelNo", modelNo);
                    userData.put("noc", noc);
                    userData.put("kForm", kForm);
                    userData.put("owner", owner);
                    userData.put("cnic",cnic);
                    userData.put("number", number);
                    userData.put("currentLat", currentLat);
                    userData.put("currentLong", currentLng);

                    String jasonString = userData.toString();
                    long newRowId=dbHelper.insertSignupData(jasonString, imagePath);
                    if (newRowId != -1){
                        Toast.makeText(petrolform.this, "Signup Data Successfully Saved", Toast.LENGTH_SHORT).show();
                        Intent intent= new Intent(petrolform.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }else{
                        Toast.makeText(petrolform.this, "Failed to save signup data locally.", Toast.LENGTH_SHORT).show();
                    }

                } catch (NumberFormatException e) {
                     Log.e("petrolform", "Invalid number format for age, lat, or long: " + e.getMessage());
                     Toast.makeText(petrolform.this, "Please enter valid numbers for CNIC, latitude, and longitude.", Toast.LENGTH_SHORT).show();
                } catch (JSONException e) {
                     Log.e("petrolform", "Error creating JSON object: " + e.getMessage());
                     Toast.makeText(petrolform.this, "Error processing data for saving.", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e("petrolform", "An unexpected error occurred: " + e.getMessage(), e);
                    Toast.makeText(petrolform.this, "An error occurred during submission.", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            cameraLauncher.launch(takePictureIntent);
        }
    }
}
