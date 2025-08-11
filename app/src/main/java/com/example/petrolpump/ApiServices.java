package com.example.petrolpump;


import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiServices {

        @FormUrlEncoded
        @POST("/Petrolpump/pumplogin")
        Call<LoginResponse> loginUser(
                @Field("username") String username,
                @Field("password") String password
        );

        @Multipart
        @POST("/Petrolpump/upload") // Adjust if app is not deployed under /Petrolpump
        Call<String> uploadData(
                @Part("userJson") RequestBody userJson,
                @Part MultipartBody.Part imageFile
        );

}
